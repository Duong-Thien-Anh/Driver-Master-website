import { pageMetadata } from "@/shared/seo";
import { PageSchema } from "@/shared/components/PageSchema";
import { TuitionPage } from "@/features/tuition/TuitionPage";
import { MarketingLayout } from "@/shared/components/MarketingLayout";

export const metadata = pageMetadata("/hoc-phi");

export const dynamic = "force-dynamic";

export default function TuitionRoute() {
  return (
    <MarketingLayout>
      <PageSchema path="/hoc-phi" />
      <TuitionPage />
    </MarketingLayout>
  );
}
