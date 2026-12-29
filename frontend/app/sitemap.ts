import type { MetadataRoute } from "next";
import { origin, pages } from "@/shared/seo";

export default function sitemap(): MetadataRoute.Sitemap {
  return Object.keys(pages).map((path) => ({ url: new URL(path, origin).href }));
}
