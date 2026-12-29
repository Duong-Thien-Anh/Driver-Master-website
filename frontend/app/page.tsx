import { pageMetadata } from "@/shared/seo";
import { PageSchema } from "@/shared/components/PageSchema";
import { LandingPage } from "@/features/landing/LandingPage";
import { getCourses } from "@/server/courses/course-service";

export const metadata = pageMetadata("/");

export const dynamic = "force-dynamic";

export default async function Home() {
  return (
    <>
      <PageSchema path="/" />
      <LandingPage courses={await getCourses()} />
    </>
  );
}
