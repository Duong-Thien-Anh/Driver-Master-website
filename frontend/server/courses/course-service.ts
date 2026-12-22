import { cache } from "react";
import { coursePresentation, type Course } from "@/features/courses/data/course-catalog";

export type { Course } from "@/features/courses/data/course-catalog";

type ApiCourse = {
  id: string;
  slug: string;
  name: string;
  description: string;
  licenseClass: string;
  tuitionFee: number;
  durationText: string;
};

export const getCourses = cache(async (): Promise<Course[]> => {
  const base = process.env.BACKEND_API_URL || process.env.NEXT_PUBLIC_BACKEND_API_URL || "http://localhost:8080/api/v1";
  const courses: Course[] = [];
  let page = 0;
  let totalPages: number;
  do {
    const response = await fetch(`${base}/courses?page=${page}&size=100`, {
      cache: "no-store", signal: AbortSignal.timeout(8000),
    });
    if (!response.ok) throw new Error("Không tải được danh sách khóa học.");
    const data = await response.json() as { content: ApiCourse[]; totalPages: number };
    totalPages = data.totalPages;
    for (const row of data.content) {
      const presentation = coursePresentation.find(course => course.code === row.licenseClass);
      courses.push({
        id: row.id, code: row.licenseClass, title: row.name, description: row.description,
        tuition: row.tuitionFee, category: presentation?.category || row.licenseClass,
        vehicle: presentation?.vehicle || row.durationText,
        features: presentation?.features || [], accent: presentation?.accent || "blue",
      });
    }
    page++;
  } while (page < totalPages);
  return courses;
});
