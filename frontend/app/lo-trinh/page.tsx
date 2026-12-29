import { pageMetadata } from "@/shared/seo";
import { PageSchema } from "@/shared/components/PageSchema";
import { RoadmapPage } from "@/features/roadmap/RoadmapPage";
import { MarketingLayout } from "@/shared/components/MarketingLayout";

export const metadata = pageMetadata("/lo-trinh");

export default function RoadmapRoute() {
  return (
    <MarketingLayout>
      <PageSchema path="/lo-trinh" />
      <RoadmapPage />
    </MarketingLayout>
  );
}
