import { fitShrink, searchShrink } from "./shrink";

const TOLERANCE = 1;
const MIN_ZOOM = 0.25;
export const FIT_VAR = "--ribalta-fit";

type Edges = { top: number; right: number; bottom: number; left: number };

function flowBlocks(page: HTMLElement) {
  return Array.from(page.children).filter(
    (child): child is HTMLElement => child instanceof HTMLElement && child.tagName !== "STYLE" && !child.classList.contains("ribalta-overlay"),
  );
}

function spillsOut(element: Element, limits: Edges): boolean {
  if (element instanceof HTMLElement && element.style.position === "absolute") return false;
  const rect = element.getBoundingClientRect();
  if (rect.width > 0 || rect.height > 0) {
    if (rect.top < limits.top || rect.bottom > limits.bottom || rect.left < limits.left || rect.right > limits.right) return true;
  }
  if (!(element instanceof HTMLElement) || getComputedStyle(element).overflow === "hidden") return false;
  return Array.from(element.children).some((child) => spillsOut(child, limits));
}

function edges(page: HTMLElement, padded: boolean): Edges {
  const bounds = page.getBoundingClientRect();
  const scale = page.offsetHeight ? bounds.height / page.offsetHeight : 1;
  const style = getComputedStyle(page);
  const inset = (value: string) => (padded ? (parseFloat(value) || 0) * scale : 0) - TOLERANCE * scale;
  return {
    top: bounds.top + inset(style.paddingTop),
    right: bounds.right - inset(style.paddingRight),
    bottom: bounds.bottom - inset(style.paddingBottom),
    left: bounds.left + inset(style.paddingLeft),
  };
}

export function fitPage(page: HTMLElement): number {
  const blocks = flowBlocks(page);
  const apply = (zoom: number) => {
    if (zoom === 1) page.style.removeProperty(FIT_VAR);
    else page.style.setProperty(FIT_VAR, String(zoom));
    for (const block of blocks) block.style.zoom = zoom === 1 ? "" : String(zoom);
  };
  const exceeds = (padded: boolean) => {
    const limits = edges(page, padded);
    return blocks.some((block) => spillsOut(block, limits));
  };
  apply(1);
  if (!page.getBoundingClientRect().height || !exceeds(false)) return 1;
  const zoomAt = (factor: number) => MIN_ZOOM + (1 - MIN_ZOOM) * factor;
  return zoomAt(
    searchShrink(
      (factor) => apply(zoomAt(factor)),
      () => exceeds(true),
    ),
  );
}

export function fitContent(page: HTMLElement, fixed: boolean): number {
  page.style.removeProperty(FIT_VAR);
  for (const block of flowBlocks(page)) block.style.zoom = "";
  fitShrink(page);
  return fixed ? fitPage(page) : 1;
}
