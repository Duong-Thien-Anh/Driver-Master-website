import { NextResponse } from "next/server";
import { getCourses } from "@/server/courses/course-service";

export const dynamic = "force-dynamic";

export async function GET() {
  return NextResponse.json({ courses: await getCourses() });
}
