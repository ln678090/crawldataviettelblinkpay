

drop table if exists sim_expire_result;

create table if not exists sim_expire_result (
    iccid varchar(64) PRIMARY KEY,
    expiry_date varchar(40) not null,
    is_expired boolean,
    last_crawled timestamptz not null
);


drop table if exists sim_iccid_serial;

create table if not exists sim_iccid_serial (
   
    iccid varchar(64) PRIMARY KEY,
    serial_number varchar(64) not null
);
