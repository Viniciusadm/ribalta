import { describe, expect, it } from "vitest";
import { fitContent, fitPage } from "@ribaltalang/renderer/fit";

function place(element: HTMLElement, box: () => { top: number; height: number }) {
  element.getBoundingClientRect = () => {
    const { top, height } = box();
    return { top, height, bottom: top + height, left: 200, width: 400, right: 600, x: 200, y: top, toJSON: () => ({}) };
  };
}

function fakePage(contentHeight: number) {
  const page = document.createElement("div");
  page.style.padding = "100px";
  page.getBoundingClientRect = () => new DOMRect(0, 0, 1920, 1000);
  const block = document.createElement("div");
  place(block, () => ({ top: 100, height: contentHeight * Number(block.style.zoom || 1) }));
  page.append(block);
  return { page, block };
}

describe("fitPage", () => {
  it("leaves a page that fits untouched", () => {
    const { page, block } = fakePage(700);
    expect(fitPage(page)).toBe(1);
    expect(block.style.zoom).toBe("");
  });

  it("keeps content that only reaches into the padding, since nothing is cut", () => {
    const { page } = fakePage(880);
    expect(fitPage(page)).toBe(1);
  });

  it("zooms out until the content is inside the padding", () => {
    const { page, block } = fakePage(1600);
    const factor = fitPage(page);
    expect(Number(block.style.zoom)).toBe(factor);
    expect(Number(page.style.getPropertyValue("--ribalta-fit"))).toBe(factor);
    expect(1600 * factor).toBeLessThanOrEqual(801);
    expect(1600 * factor).toBeGreaterThan(790);
  });

  it("ignores blocks placed by hand and the overlay", () => {
    const { page } = fakePage(700);
    const placed = document.createElement("div");
    placed.style.position = "absolute";
    place(placed, () => ({ top: 900, height: 400 }));
    page.firstElementChild!.append(placed);
    const overlay = document.createElement("div");
    overlay.className = "ribalta-overlay";
    place(overlay, () => ({ top: 900, height: 400 }));
    page.append(overlay);
    expect(fitPage(page)).toBe(1);
  });

  it("goes back to full size when the content shrinks again", () => {
    let height = 1600;
    const { page, block } = fakePage(0);
    place(block, () => ({ top: 100, height: height * Number(block.style.zoom || 1) }));
    expect(fitContent(page, true)).toBeLessThan(1);
    height = 600;
    expect(fitContent(page, true)).toBe(1);
    expect(block.style.zoom).toBe("");
    expect(page.style.getPropertyValue("--ribalta-fit")).toBe("");
  });

  it("does not touch pages that grow with their content", () => {
    const { page, block } = fakePage(1600);
    expect(fitContent(page, false)).toBe(1);
    expect(block.style.zoom).toBe("");
  });
});
