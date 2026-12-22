import { getCourses } from "@/server/courses/course-service";
import { CoursesPage } from "@/features/courses/CoursesPage";
import { MarketingLayout } from "@/shared/components/MarketingLayout";

export const dynamic = "force-dynamic";

export default async function CoursesRoute() {
  return <MarketingLayout><CoursesPage courses={await getCourses()} /></MarketingLayout>;
}
