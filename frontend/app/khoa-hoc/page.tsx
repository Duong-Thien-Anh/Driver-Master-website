import { pageMetadata } from "@/shared/seo";
import { PageSchema } from "@/shared/components/PageSchema";
import { getCourses } from "@/server/courses/course-service";
import { CoursesPage } from "@/features/courses/CoursesPage";
import { MarketingLayout } from "@/shared/components/MarketingLayout";

export const metadata = pageMetadata("/khoa-hoc");

export const dynamic = "force-dynamic";

export default async function CoursesRoute() {
  const courses = await getCourses();
  return (
    <MarketingLayout>
      <PageSchema path="/khoa-hoc" courses={courses} />
      <CoursesPage courses={courses} />
    </MarketingLayout>
  );
}
