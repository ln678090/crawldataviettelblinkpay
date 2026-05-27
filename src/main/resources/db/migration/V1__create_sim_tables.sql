create table if not exists sim_expire_result (
    id uuid primary key,
    iccid varchar(64) not null,
    expiry_date varchar(40) not null,
    is_expired boolean,
    last_crawled timestamptz not null
);

create unique index if not exists ux_sim_expire_result_iccid
    on sim_expire_result (iccid);

create table if not exists sim_iccid_serial (
    id uuid primary key,
    iccid varchar(64) not null,
    serial_number varchar(64) not null
);

create unique index if not exists ux_sim_iccid_serial_iccid
    on sim_iccid_serial (iccid);

create index if not exists idx_sim_iccid_serial_serial_number
    on sim_iccid_serial (serial_number);