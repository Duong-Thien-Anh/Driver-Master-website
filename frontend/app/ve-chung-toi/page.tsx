import { pageMetadata } from "@/shared/seo";
import { PageSchema } from "@/shared/components/PageSchema";
import { AboutPage } from "@/features/about/AboutPage";
import { MarketingLayout } from "@/shared/components/MarketingLayout";

export const metadata = pageMetadata("/ve-chung-toi");

export default function AboutRoute() {
  return (
    <MarketingLayout>
      <PageSchema path="/ve-chung-toi" />
      <AboutPage />
    </MarketingLayout>
  );
}
