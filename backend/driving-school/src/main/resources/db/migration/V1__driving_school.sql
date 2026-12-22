create table users (
    id uuid primary key default gen_random_uuid(),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    email varchar(254) unique not null,
    password_hash varchar(100) not null,
    full_name varchar(100) not null,
    role varchar(16) not null check (role='ADMIN'),
    active boolean not null
);
create table courses (
    id uuid primary key default gen_random_uuid(),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    slug varchar(120) unique not null,
    name varchar(200) not null,
    license_class varchar(60) not null,
    description text not null,
    tuition_fee numeric(12,0) not null check (tuition_fee >= 0),
    duration_text varchar(120) not null,
    published boolean not null
);
create table class_sessions (
    id uuid primary key default gen_random_uuid(),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    course_id uuid not null references courses,
    start_date date not null,
    location varchar(160) not null,
    capacity integer not null check (capacity > 0),
    enrolled_count integer not null default 0 check (enrolled_count between 0 and capacity),
    status varchar(16) not null check (status in ('OPEN','CLOSED')),
    unique (id,course_id)
);
create table enrollments (
    id uuid primary key default gen_random_uuid(),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    course_id uuid not null references courses,
    class_session_id uuid,
    foreign key (class_session_id,course_id) references class_sessions(id,course_id),
    full_name varchar(100) not null,
    phone varchar(16) not null,
    email varchar(254),
    note text,
    status varchar(16) not null check (status in ('NEW','CONTACTED','CONFIRMED','CANCELLED'))
);
create unique index enrollment_active_phone on enrollments(course_id,phone) where status <> 'CANCELLED';
create table posts (
    id uuid primary key default gen_random_uuid(),
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    slug varchar(120) unique not null,
    title varchar(200) not null,
    summary text not null,
    content text not null,
    published_at timestamptz
);
alter table users enable row level security;
alter table courses enable row level security;
alter table class_sessions enable row level security;
alter table enrollments enable row level security;
alter table posts enable row level security;
