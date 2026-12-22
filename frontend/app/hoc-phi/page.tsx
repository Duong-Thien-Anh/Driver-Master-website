import { TuitionPage } from "@/features/tuition/TuitionPage";
import { MarketingLayout } from "@/shared/components/MarketingLayout";

export const dynamic = "force-dynamic";

export default function TuitionRoute() {
  return <MarketingLayout><TuitionPage /></MarketingLayout>;
}
