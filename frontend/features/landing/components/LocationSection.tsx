import { admissionsOffice, trainingLocation } from "@/features/courses/data/course-catalog";

const locations = [
  { name: "Địa điểm học", address: trainingLocation, color: "bg-[#cfe8ff]" },
  { name: "Văn phòng tuyển sinh", address: admissionsOffice, color: "bg-[#bdebd0]" },
];

export function LocationSection() {
  return (
    <section id="vi-tri" aria-labelledby="location-heading" className="mx-auto w-[min(1180px,calc(100%-40px))] scroll-mt-6 py-12 max-[680px]:w-[calc(100%-32px)]">
      <h2 id="location-heading" className="mb-6 font-display text-[clamp(30px,4vw,44px)] leading-tight font-extrabold">
        Học và đăng ký ở đâu?
      </h2>
      <div className="grid min-w-0 gap-6 md:grid-cols-2">
        {locations.map(({ name, address, color }) => {
          const query = encodeURIComponent(address);
          return (
            <article key={name} className={`flex min-w-0 flex-col overflow-hidden rounded-[22px] border-2 border-[#14284b] shadow-[4px_5px_0_#14284b] ${color}`}>
              <div className="grow p-5">
                <h3 className="font-display text-2xl font-extrabold">{name}</h3>
                <p className="mt-1 text-sm leading-relaxed font-bold">{address}</p>
              </div>
              <div className="relative w-full min-w-0 aspect-[4/3] overflow-hidden border-y-2 border-[#14284b] md:aspect-auto md:h-80">
                <iframe
                  title={`Bản đồ ${name.toLowerCase()} tại ${address}`}
                  src={`https://www.google.com/maps?q=${query}&hl=vi&output=embed`}
                  loading="lazy"
                  referrerPolicy="no-referrer-when-downgrade"
                  allowFullScreen
                  className="absolute inset-0 block h-full w-full border-0"
                />
              </div>
              <a
                href={`https://www.google.com/maps/dir/?api=1&destination=${query}`}
                target="_blank"
                rel="noopener noreferrer"
                aria-label={`Chỉ đường đến ${name.toLowerCase()} trên Google Maps`}
                className="flex min-h-13 items-center justify-between px-5 font-extrabold hover:bg-[#ffc93c]"
              >
                Chỉ đường trên Google Maps <span aria-hidden="true">↗</span>
              </a>
            </article>
          );
        })}
      </div>
    </section>
  );
}
