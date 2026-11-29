set time zone 'utc';
create extension if not exists "uuid-ossp";

drop table if exists tasks;
drop table if exists users;
drop type if exists task_status;

create type task_status as enum ('completed', 'not_completed');

create table users (
  id            uuid primary key default uuid_generate_v4(),
  name          varchar(75) not null,
  email         varchar(254) unique not null,
  password_hash varchar(100) not null,
  created_at    timestamptz not null default now(),
  updated_at    timestamptz not null default now()
);

create table tasks (
  id         uuid primary key default uuid_generate_v4(),
  task_owner uuid not null references users (id) on delete cascade,
  status     task_status not null default 'not_completed',
  title      varchar not null,
  content    varchar not null,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create index idx_tasks_task_owner on tasks (task_owner);