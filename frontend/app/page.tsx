import { LandingPage } from "@/features/landing/LandingPage";
import { getCourses } from "@/server/courses/course-service";

export const dynamic = "force-dynamic";

export default async function Home() {
  return <LandingPage courses={await getCourses()} />;
}
