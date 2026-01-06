DROP database if exists complisutra;

CREATE database complisutra;

USE complisutra;


DROP TABLE IF EXISTS revision_info_seq;
CREATE TABLE revision_info_seq (
  next_val bigint DEFAULT NULL
);

insert into revision_info_seq values (1);

DROP TABLE IF EXISTS revision_info;
CREATE TABLE revision_info (
  rev_id int NOT NULL,
  rev_timestamp bigint DEFAULT NULL,
  user_id varchar(255) DEFAULT NULL,
  PRIMARY KEY (rev_id)
);

DROP TABLE IF EXISTS parent_organisation;
CREATE TABLE parent_organisation (
    parent_organisation_id INTEGER  AUTO_INCREMENT  COMMENT 'unique identifier for each parent organisation',
    organisation_name VARCHAR(255) COMMENT 'parent organisation name of the parent organisation',
    cin_number VARCHAR (255) COMMENT 'company identification number of the parent organisation',
    gst_number VARCHAR(25) COMMENT 'gst number of the parent organisation',
    pan_number VARCHAR(25)COMMENT 'pan number of the parent organisation',
    organisation_address VARCHAR(400) COMMENT 'organisation address  of parent organisation',
    organisation_logo VARCHAR(50) COMMENT ' parent organisation logo of the parent organisation',
    type_of_organisation VARCHAR(50)COMMENT 'type of parent organisation',
    supervisory_authority VARCHAR (100)COMMENT 'supervisory authority of parent organisation',
    type_of_authorisation VARCHAR(100)COMMENT 'type of authorisation of parent organisation',
    any_specific_regulatory_condition VARCHAR (200)COMMENT 'any specific regulatory condition of parent organisation',
    is_active bit(1) COMMENT 'is parent organisation is active or not',
    created_by VARCHAR(50) COMMENT 'record created time',
    created_time TIMESTAMP null  COMMENT 'record created time',
    last_modified_by VARCHAR(50) COMMENT 'last record modified by',
    last_modified_date TIMESTAMP null,
	PRIMARY KEY(parent_organisation_id)
);

DROP TABLE IF EXISTS parent_organisation_audit;
CREATE TABLE parent_organisation_audit (
    parent_organisation_id INTEGER  AUTO_INCREMENT,
    organisation_name VARCHAR(255) ,
    cin_number VARCHAR (255),
    gst_number VARCHAR(25),
    pan_number VARCHAR(25),
    organisation_address VARCHAR(400),
    organisation_logo VARCHAR(50),
    type_of_organisation VARCHAR(50),
    supervisory_authority VARCHAR (100),
    type_of_authorisation VARCHAR(100),
    any_specific_regulatory_condition VARCHAR (200),
    is_active bit(1),
    created_by VARCHAR(50),
    created_time TIMESTAMP null,
    last_modified_by VARCHAR(50),
    last_modified_date TIMESTAMP null,
    revision_id int NOT NULL,
    revision_type tinyint DEFAULT NULL,
    PRIMARY KEY(parent_organisation_id,revision_id),
    FOREIGN KEY (revision_id) REFERENCES revision_info(rev_id)
);



DROP TABLE IF EXISTS organisation;
CREATE TABLE organisation(
    organisation_id INTEGER AUTO_INCREMENT COMMENT 'unique identifier for organisation',
    organisation_name VARCHAR(150)  COMMENT 'name of the organisation',
    organisation_type VARCHAR(100) COMMENT 'type of the organisation',
    organisation_description VARCHAR(255) COMMENT 'description of the organisation',
    business_activity_and_volume VARCHAR(255) COMMENT 'business activity and volume of parent organisation',
    number_of_non_compliance_reported  VARCHAR(400) COMMENT 'number of non complianced reported organisation ',
    awareness_of_employees  VARCHAR(400) COMMENT 'awareness of employees of organisation',
    inc_dec_risk_changes_in_product_or_process  VARCHAR(400) COMMENT 'inc dec risk changes in product or process of organisation',
    automation_of_the_requirements  VARCHAR(400) COMMENT 'automation of requirements of organisation',
    parent_id INTEGER COMMENT 'self referencing parent id of organisation',
    parent_organisation_id INTEGER COMMENT 'id of parent organisation table of organisation',
    revenue INTEGER COMMENT 'revenue of organisation',
    expenditure INTEGER COMMENT 'expenditure of organisation',
    market_share INTEGER COMMENT 'market share of organisation',
    technology INTEGER COMMENT 'technology of organisation',
    people_and_process INTEGER  COMMENT 'people and process of organisation',
    legal_and_regulatory INTEGER COMMENT 'legal and regulatory of organisation',
    external_complications INTEGER COMMENT 'external complication of organisation',
    market_and_reputation INTEGER COMMENT 'market and reputation of organisation',
    estimate_of_chance_on_enterprise_impact INTEGER COMMENT 'estimate of chance on enterprise impact of organisation' ,
    total_enterprise_impact INTEGER COMMENT 'total enterprise impact of organisation',
    total_enterprise_risk INTEGER COMMENT ' total enterprise risk of organisation',
    interpretation VARCHAR(50) COMMENT 'interpretation of organisation',
      is_active bit(1) COMMENT 'event description of the notification setup',
      created_time datetime(1) COMMENT 'record created time',
      created_by varchar(150) COMMENT 'record created name',
      last_modified_date datetime(1) COMMENT 'last record modified time',
      last_modified_by varchar(150)  COMMENT 'last record modified name',
    PRIMARY KEY(organisation_id),
    FOREIGN KEY (parent_organisation_id) REFERENCES parent_organisation (parent_organisation_id)
);


DROP TABLE IF EXISTS organisation_audit;
CREATE TABLE organisation_audit(
    organisation_id INTEGER AUTO_INCREMENT,
    organisation_name VARCHAR(150),
    organisation_type VARCHAR(100),
    organisation_description VARCHAR(255),
    business_activity_and_volume VARCHAR(255),
    number_of_non_compliance_reported  VARCHAR(400),
    awareness_of_employees  VARCHAR(400),
    inc_dec_risk_changes_in_product_or_process  VARCHAR(400),
    automation_of_the_requirements  VARCHAR(400),
    assessment_level_compliance_requirements  VARCHAR(400),
    region VARCHAR(100),
    category VARCHAR(100),
    size INTEGER,
    parent_id INTEGER,
    parent_organisation_id INTEGER,
    revenue INTEGER,
    expenditure INTEGER,
    market_share INTEGER,
    technology INTEGER,
    people_and_process INTEGER,
    legal_and_regulatory INTEGER,
    external_complications INTEGER,
    market_and_reputation INTEGER,
    estimate_of_chance_on_enterprise_impact INTEGER,
    total_enterprise_impact INTEGER,
    total_enterprise_risk INTEGER,
    interpretation VARCHAR(50),
    is_active bit(1),
    created_by VARCHAR(50),
    created_time TIMESTAMP null,
    last_modified_by VARCHAR(50),
    last_modified_date TIMESTAMP null,
    revision_id int NOT NULL,
    revision_type tinyint DEFAULT NULL,
PRIMARY KEY(organisation_id, revision_id),
FOREIGN KEY (revision_id) REFERENCES revision_info(rev_id)
);

DROP TABLE IF EXISTS user_profile;
CREATE TABLE user_profile (
    user_id INTEGER  AUTO_INCREMENT COMMENT 'unique identifier for user profile',
    user_name VARCHAR(50) COMMENT 'user name of user profile',
    prefix VARCHAR(25) COMMENT 'prefix of  of user',
    first_name VARCHAR(150) COMMENT 'first name of user profile',
    middle_name VARCHAR(150) COMMENT 'middle name of user profile',
    last_name VARCHAR(150) COMMENT 'last name of user profile',
    country_name VARCHAR(50) COMMENT 'country name of user profile',
    state VARCHAR(50) COMMENT 'state of user profile',
    city VARCHAR(50) COMMENT 'city  of user profile',
    address VARCHAR(150)COMMENT 'address of user profile',
    email VARCHAR(50) COMMENT 'email of user profile',
    mobile_no VARCHAR(50) COMMENT 'mobile number of user profile',
    whatsapp_mobile_no VARCHAR(50) COMMENT 'whatsapp no of user profile',
    date_of_birth VARCHAR(50) COMMENT 'date of birth of user profile',
    organisation_id int COMMENT 'organisation to which user profile belongs',
    is_active bit(1) COMMENT 'user profile is active',
    created_time TIMESTAMP null COMMENT 'record created time',
    created_by varchar(150) COMMENT 'record created by',
    last_modified_date TIMESTAMP COMMENT 'last record modified time',
    last_modified_by varchar(150) COMMENT 'last record modified by',
	PRIMARY KEY(user_id),
	FOREIGN KEY (organisation_id) REFERENCES organisation (organisation_id)
);

DROP TABLE IF EXISTS user_profile_audit;
CREATE TABLE user_profile_audit (
    user_id INTEGER  AUTO_INCREMENT,
    user_name VARCHAR(50),
    prefix VARCHAR(25),
    first_name VARCHAR(150),
    middle_name VARCHAR(150),
    last_name VARCHAR(150),
    country_name VARCHAR(50),
    state VARCHAR(50),
    city VARCHAR(50),
    address VARCHAR(150),
    email VARCHAR(50),
    mobile_no VARCHAR(50),
    whatsapp_mobile_no VARCHAR(50),
    date_of_birth VARCHAR(50),
    organisation_id int,
    is_active bit(1),
    created_by VARCHAR(50),
    created_time TIMESTAMP null,
    last_modified_by VARCHAR(50),
    last_modified_date TIMESTAMP null,
    revision_id int NOT NULL,
    revision_type tinyint DEFAULT NULL,
PRIMARY KEY(user_id, revision_id),
FOREIGN KEY (revision_id) REFERENCES revision_info(rev_id)
);



insert into user_profile(user_name, first_name, is_active) values('superadmin', 'superadmin', true);
insert into user_profile(user_name, first_name, is_active) values('processcreator', 'processcreator', true);

DROP TABLE IF EXISTS user;
CREATE TABLE user (
    user_id INTEGER COMMENT 'unique identifier for user ',
    password VARCHAR(150) COMMENT 'password  of user',
    is_lock bit(1) COMMENT 'user attempted all login per day or not ',
    failed_count int COMMENT' failed count of user table ',
    success_count int COMMENT' success count of user table ',
    success_attempt_time TIMESTAMP null COMMENT'success attempt time of user table ',
    failed_attempt_time TIMESTAMP null COMMENT'failed attempt time of user table ',
    is_password_reset bit(1) COMMENT'user has reset password of user table ',
    lock_time TIMESTAMP null COMMENT'lock time of user table ',
    created_time TIMESTAMP null COMMENT 'record created time',
    created_by varchar(150) COMMENT 'record created by',
    last_modified_date TIMESTAMP COMMENT 'last record modified time',
    last_modified_by varchar(150) COMMENT 'last record modified by',
	PRIMARY KEY(user_id)
);

-- password test123
insert into user(user_id, password) values (1, '$2a$10$tLSvJ1FLRLiauN4rvLSgiu0fO1YHikZ2bzcj3y8AH.ykibP25glwW');
-- insert into user(user_id, password) values (2, '$2a$10$tLSvJ1FLRLiauN4rvLSgiu0fO1YHikZ2bzcj3y8AH.ykibP25glwW');
insert into user(user_id, password) values (6, '$2a$10$tLSvJ1FLRLiauN4rvLSgiu0fO1YHikZ2bzcj3y8AH.ykibP25glwW');

DROP TABLE IF EXISTS role_master;
CREATE TABLE role_master (
    role_id INTEGER  AUTO_INCREMENT COMMENT 'unique identifier for role master',
    role_name VARCHAR(250) COMMENT 'name of role of role master',
    role_description VARCHAR(500) COMMENT 'role description  of role master',
    role_group VARCHAR(250) COMMENT 'role group of role master',
    is_active bit(1) COMMENT 'user is active  of role master',
    created_time TIMESTAMP null COMMENT 'record created time',
    created_by varchar(150) COMMENT 'record created by',
    last_modified_date TIMESTAMP COMMENT 'last record modified time',
    last_modified_by varchar(150) COMMENT 'last record modified by',
	PRIMARY KEY(role_id)
);


INSERT INTO role_master (role_name, role_description, is_active, role_group)
SELECT * FROM (SELECT 'SUPER_ADMIN' as role_name, '' as role_description, true, '' as role_group)as
tmp WHERE NOT EXISTS (SELECT role_name FROM role_master WHERE role_name='SUPER_ADMIN') LIMIT 1;

INSERT INTO role_master (role_name, role_description, is_active, role_group)
SELECT * FROM (SELECT 'ADMIN' as role_name, '' as role_description, true, 'ADMIN' as role_group)as
tmp WHERE NOT EXISTS (SELECT role_name FROM role_master WHERE role_name='ADMIN') LIMIT 1;

INSERT INTO role_master (role_name, role_description, is_active, role_group)
SELECT * FROM (SELECT 'PROCESS_CREATOR' as role_name, '' as role_description, true, 'PROCESS' as role_group)as
tmp WHERE NOT EXISTS (SELECT role_name FROM role_master WHERE role_name='PROCESS_CREATOR') LIMIT 1;

INSERT INTO role_master (role_name, role_description, is_active, role_group)
SELECT * FROM (SELECT 'PROCESS_VALIDATOR' as role_name, '' as role_description, true, 'PROCESS' as role_group)as
tmp WHERE NOT EXISTS (SELECT role_name FROM role_master WHERE role_name='PROCESS_VALIDATOR') LIMIT 1;

INSERT INTO role_master (role_name, role_description, is_active, role_group)
SELECT * FROM (SELECT 'DEFAULT_USER' as role_name, '' as role_description, true, 'DEFAULT USER' as role_group)as
tmp WHERE NOT EXISTS (SELECT role_name FROM role_master WHERE role_name='DEFAULT_USER') LIMIT 1;


INSERT INTO role_master (role_name, role_description, is_active, role_group)
SELECT * FROM (SELECT 'RISK_OWNER' as role_name, '' as role_description, true, 'RISK AND CONTROL' as role_group)as
tmp WHERE NOT EXISTS (SELECT role_name FROM role_master WHERE role_name='RISK_OWNER') LIMIT 1;

INSERT INTO role_master (role_name, role_description, is_active, role_group)
SELECT * FROM (SELECT 'CONTROL_OWNER' as role_name, '' as role_description, true, 'RISK AND CONTROL' as role_group)as
tmp WHERE NOT EXISTS (SELECT role_name FROM role_master WHERE role_name='CONTROL_OWNER') LIMIT 1;

INSERT INTO role_master (role_name, role_description, is_active, role_group)
SELECT * FROM (SELECT 'RISK_CONTROL_MAPPING_CREATOR' as role_name, '' as role_description, true, 'RISK AND CONTROL' as role_group)as
tmp WHERE NOT EXISTS (SELECT role_name FROM role_master WHERE role_name='RISK_CONTROL_MAPPING_CREATOR') LIMIT 1;

INSERT INTO role_master (role_name, role_description, is_active, role_group)
SELECT * FROM (SELECT 'RISK_CONTROL_MAPPING_VALIDATOR' as role_name, '' as role_description, true, 'RISK AND CONTROL' as role_group)as
tmp WHERE NOT EXISTS (SELECT role_name FROM role_master WHERE role_name='RISK_CONTROL_MAPPING_VALIDATOR') LIMIT 1;


INSERT INTO role_master (role_name, role_description, is_active, role_group)
SELECT * FROM (SELECT 'CIRCULAR_CREATOR' as role_name, '' as role_description, true, 'CIRCULAR' as role_group)as
tmp WHERE NOT EXISTS (SELECT role_name FROM role_master WHERE role_name='CIRCULAR_CREATOR') LIMIT 1;

INSERT INTO role_master (role_name, role_description, is_active, role_group)
SELECT * FROM (SELECT 'CIRCULAR_VALIDATOR' as role_name, '' as role_description, true, 'CIRCULAR' as role_group)as
tmp WHERE NOT EXISTS (SELECT role_name FROM role_master WHERE role_name='CIRCULAR_VALIDATOR') LIMIT 1;


INSERT INTO role_master (role_name, role_description, is_active, role_group)
SELECT * FROM (SELECT 'INCIDENT_CREATOR' as role_name, '' as role_description, true, 'INCIDENT' as role_group)as
tmp WHERE NOT EXISTS (SELECT role_name FROM role_master WHERE role_name='INCIDENT_CREATOR') LIMIT 1;

INSERT INTO role_master (role_name, role_description, is_active, role_group)
SELECT * FROM (SELECT 'INCIDENT_VALIDATOR' as role_name, '' as role_description, true, 'INCIDENT' as role_group)as
tmp WHERE NOT EXISTS (SELECT role_name FROM role_master WHERE role_name='INCIDENT_VALIDATOR') LIMIT 1;

INSERT INTO role_master (role_name, role_description, is_active, role_group)
SELECT * FROM (SELECT 'INCIDENT_APPROVER' as role_name, '' as role_description, true, 'INCIDENT' as role_group)as
tmp WHERE NOT EXISTS (SELECT role_name FROM role_master WHERE role_name='INCIDENT_APPROVER') LIMIT 1;


INSERT INTO role_master (role_name, role_description, is_active, role_group)
SELECT * FROM (SELECT 'BREACH_CREATOR' as role_name, '' as role_description, true, 'BREACH' as role_group)as
tmp WHERE NOT EXISTS (SELECT role_name FROM role_master WHERE role_name='BREACH_CREATOR') LIMIT 1;

INSERT INTO role_master (role_name, role_description, is_active, role_group)
SELECT * FROM (SELECT 'BREACH_ACCEPTOR' as role_name, '' as role_description, true, 'BREACH' as role_group)as
tmp WHERE NOT EXISTS (SELECT role_name FROM role_master WHERE role_name='BREACH_ACCEPTOR') LIMIT 1;
--
--INSERT INTO role_master (role_name, role_description, is_active, role_group)
--SELECT * FROM (SELECT 'ISSUE_REMEDIATER' as role_name, '' as role_description, true, 'BREACH' as role_group)as
--tmp WHERE NOT EXISTS (SELECT role_name FROM role_master WHERE role_name='BREACH_REMEDIATER') LIMIT 1;

INSERT INTO role_master (role_name, role_description, is_active, role_group)
SELECT * FROM (SELECT 'BREACH_APPROVER' as role_name, '' as role_description, true, 'BREACH' as role_group)as
tmp WHERE NOT EXISTS (SELECT role_name FROM role_master WHERE role_name='BREACH_APPROVER') LIMIT 1;

INSERT INTO role_master (role_name, role_description, is_active, role_group)
SELECT * FROM (SELECT 'BREACH_REJECTOR' as role_name, '' as role_description, true, 'BREACH' as role_group)as
tmp WHERE NOT EXISTS (SELECT role_name FROM role_master WHERE role_name='BREACH_REJECTOR') LIMIT 1;


INSERT INTO role_master (role_name, role_description, is_active, role_group)
SELECT * FROM (SELECT 'RCSA_CREATOR' as role_name, '' as role_description, true, 'RCSA' as role_group)as
tmp WHERE NOT EXISTS (SELECT role_name FROM role_master WHERE role_name='RCSA_CREATOR') LIMIT 1;

INSERT INTO role_master (role_name, role_description, is_active, role_group)
SELECT * FROM (SELECT 'RCSA_ASSESSER' as role_name, '' as role_description, true, 'RCSA' as role_group)as
tmp WHERE NOT EXISTS (SELECT role_name FROM role_master WHERE role_name='RCSA_ASSESSER') LIMIT 1;

INSERT INTO role_master (role_name, role_description, is_active, role_group)
SELECT * FROM (SELECT 'RCSA_APPROVER' as role_name, '' as role_description, true, 'RCSA' as role_group)as
tmp WHERE NOT EXISTS (SELECT role_name FROM role_master WHERE role_name='RCSA_APPROVER') LIMIT 1;


INSERT INTO role_master (role_name, role_description, is_active, role_group)
SELECT * FROM (SELECT 'CRA_CREATOR' as role_name, '' as role_description, true, 'CRA' as role_group)as
tmp WHERE NOT EXISTS (SELECT role_name FROM role_master WHERE role_name='CRA_CREATOR') LIMIT 1;

INSERT INTO role_master (role_name, role_description, is_active, role_group)
SELECT * FROM (SELECT 'CRA_ASSESSER' as role_name, '' as role_description, true, 'CRA' as role_group)as
tmp WHERE NOT EXISTS (SELECT role_name FROM role_master WHERE role_name='CRA_ASSESSER') LIMIT 1;

INSERT INTO role_master (role_name, role_description, is_active, role_group)
SELECT * FROM (SELECT 'CRA_APPROVER' as role_name, '' as role_description, true, 'CRA' as role_group)as
tmp WHERE NOT EXISTS (SELECT role_name FROM role_master WHERE role_name='CRA_APPROVER') LIMIT 1;


INSERT INTO role_master (role_name, role_description, is_active, role_group)
SELECT * FROM (SELECT 'SCA_CREATOR' as role_name, '' as role_description, true, 'Self Certification' as role_group)as
tmp WHERE NOT EXISTS (SELECT role_name FROM role_master WHERE role_name='SCA_CREATOR') LIMIT 1;

INSERT INTO role_master (role_name, role_description, is_active, role_group)
SELECT * FROM (SELECT 'SCA_ASSESSER' as role_name, '' as role_description, true, 'Self Certification' as role_group)as
tmp WHERE NOT EXISTS (SELECT role_name FROM role_master WHERE role_name='SCA_ASSESSER') LIMIT 1;

INSERT INTO role_master (role_name, role_description, is_active, role_group)
SELECT * FROM (SELECT 'SCA_APPROVER' as role_name, '' as role_description, true, 'Self Certification' as role_group)as
tmp WHERE NOT EXISTS (SELECT role_name FROM role_master WHERE role_name='SCA_APPROVER') LIMIT 1;

INSERT INTO role_master (role_name, role_description, is_active, role_group)
SELECT * FROM (SELECT 'KRI_CREATOR' as role_name, '' as role_description, true, 'KRI' as role_group)as
tmp WHERE NOT EXISTS (SELECT role_name FROM role_master WHERE role_name='KRI_CREATOR') LIMIT 1;

INSERT INTO role_master (role_name, role_description, is_active, role_group)
SELECT * FROM (SELECT 'KRI_ASSESSER' as role_name, '' as role_description, true, 'KRI' as role_group)as
tmp WHERE NOT EXISTS (SELECT role_name FROM role_master WHERE role_name='KRI_ASSESSER') LIMIT 1;

INSERT INTO role_master (role_name, role_description, is_active, role_group)
SELECT * FROM (SELECT 'KRI_APPROVER' as role_name, '' as role_description, true, 'KRI' as role_group)as
tmp WHERE NOT EXISTS (SELECT role_name FROM role_master WHERE role_name='KRI_APPROVER') LIMIT 1;


DROP TABLE IF EXISTS user_role_mapping;
CREATE TABLE user_role_mapping (
    user_role_mapping_id INTEGER  AUTO_INCREMENT,
    user_id int COMMENT 'unique identifier of user_role_mapping table ',
    role_id int COMMENT 'role id of user_role_mapping table ',
    is_active bit(1) COMMENT 'event description of the notification setup',
    created_time datetime(1) COMMENT 'record created time',
    created_by varchar(150) COMMENT 'record created name',
    last_modified_date datetime(1) COMMENT 'last record modified time',
    last_modified_by varchar(150)  COMMENT 'last record modified name',
	PRIMARY KEY(user_role_mapping_id),
	FOREIGN KEY (user_id) REFERENCES user_profile (user_id) ,
	FOREIGN KEY (role_id) REFERENCES role_master (role_id)
);

insert into user_role_mapping(user_id, role_id, is_active) values (1,1, true);


DROP TABLE IF EXISTS product_master;
CREATE TABLE product_master (
    product_id INTEGER AUTO_INCREMENT COMMENT'product_id is unique id of product table',
    product_name VARCHAR(100) COMMENT' name of product of product table' ,
    product_description VARCHAR(300) COMMENT'product description of product table'  ,
    product_attachment_path VARCHAR(300) COMMENT'product attachment path of product table' ,
    is_active bit(1) COMMENT 'is active of product table',
    created_time datetime(1) COMMENT 'record created time',
    created_by varchar(150) COMMENT 'record created name',
    last_modified_date datetime(1) COMMENT 'last record modified time',
    last_modified_by varchar(150)  COMMENT 'last record modified name',
	department_id int COMMENT' department_id is reference id of organisation table' ,
	organisation_id int COMMENT' organisation_id is reference id of organisation table',
	PRIMARY KEY(product_id),
	FOREIGN KEY (organisation_id) REFERENCES organisation(organisation_id)
);

DROP TABLE IF EXISTS product_master_audit;
CREATE TABLE product_master_audit (
product_id INTEGER,
product_name VARCHAR(100) ,
is_active bit(1),
product_description VARCHAR(300) ,
product_attachment_path VARCHAR(300) ,
created_by VARCHAR(50),
created_time TIMESTAMP null,
last_modified_by VARCHAR(50),
last_modified_date TIMESTAMP null,
department_id int,
organisation_id int,
revision_id int NOT NULL,
revision_type tinyint DEFAULT NULL,
PRIMARY KEY(product_id, revision_id),
FOREIGN KEY (revision_id) REFERENCES revision_info(rev_id)
);


DROP TABLE IF EXISTS process;
CREATE TABLE process (
process_id INTEGER AUTO_INCREMENT COMMENT' process_id is unique id of process table',
process_serial_no VARCHAR(100) COMMENT'process serial no of process table',
parent_process_id INTEGER COMMENT'self referencing key of process table',
process_name VARCHAR(500) COMMENT'process name of process table' ,
department_id int COMMENT' department_id is reference id of organisation table',
organisation_id int COMMENT' organisation_id is reference id of organisation table',
circular_id int COMMENT 'circular_id is reference id of circular table',
status VARCHAR(12) COMMENT' status of process table',
process_owner VARCHAR(300) COMMENT'process owner of process table' ,
delta_notes VARCHAR(300) COMMENT'delta notes of process table',
approver_notes VARCHAR(300) COMMENT'approver notes of process table',
level1_basel_business_line VARCHAR(300) COMMENT'level1_basel_business_line of process table' ,
level2_basel_business_line VARCHAR(300) COMMENT'level2_basel_business_line of process table' ,
is_active bit(1) COMMENT'process is active ',
created_time TIMESTAMP null COMMENT 'record created time',
created_by varchar(150) COMMENT 'record created name',
last_modified_date TIMESTAMP null COMMENT 'last record modified time',
last_modified_by varchar(150)  COMMENT 'last record modified name',
PRIMARY KEY(process_id)
);

DROP TABLE IF EXISTS process_audit;
CREATE TABLE process_audit (
process_id INTEGER AUTO_INCREMENT,
process_serial_no VARCHAR(100),
parent_process_id INTEGER,
process_name VARCHAR(500) ,
organisation_id int,
department_id int,
circular_id int,
status VARCHAR(12),
is_active bit(1),
process_owner VARCHAR(300) ,
delta_notes VARCHAR(300),
approver_notes VARCHAR(300),
level1_basel_business_line VARCHAR(300) ,
level2_basel_business_line VARCHAR(300) ,
created_by VARCHAR(50),
created_time TIMESTAMP null,
last_modified_by VARCHAR(50),
last_modified_date TIMESTAMP null,
revision_id int NOT NULL,
revision_type tinyint DEFAULT NULL,
PRIMARY KEY(process_id,revision_id),
FOREIGN KEY (revision_id) REFERENCES revision_info(rev_id)
);


DROP TABLE IF EXISTS sub_process;
CREATE TABLE sub_process (
    sub_process_id INTEGER AUTO_INCREMENT COMMENT' sub_process_id is unique id of sub process table',
    sub_process_name VARCHAR(3000) COMMENT'sub process name of sub process table' ,
	process_id int  COMMENT'sub process name of sub process table',
    sub_process_owner VARCHAR(300)  COMMENT'sub process owner of sub process table',
    is_active bit(1) COMMENT' process is active ',
    created_time TIMESTAMP null COMMENT 'record created time',
    created_by varchar(150) COMMENT 'record created name',
    last_modified_date TIMESTAMP null COMMENT 'last record modified time',
    last_modified_by varchar(150)  COMMENT 'last record modified name',
	PRIMARY KEY(sub_process_id),
	FOREIGN KEY (process_id) REFERENCES process (process_id)
);


DROP TABLE IF EXISTS sub_process_audit;
CREATE TABLE sub_process_audit (
    sub_process_id INTEGER AUTO_INCREMENT,
    sub_process_name VARCHAR(500) ,
	process_id int,
    is_active bit(1),
    sub_process_owner VARCHAR(300),
    notes VARCHAR(300) ,
    created_by VARCHAR(50),
    created_time TIMESTAMP null,
    last_modified_by VARCHAR(50),
    last_modified_date TIMESTAMP null,
    revision_id int NOT NULL,
    revision_type tinyint DEFAULT NULL,
	PRIMARY KEY(sub_process_id,revision_id),
    FOREIGN KEY (revision_id) REFERENCES revision_info(rev_id)
);

DROP TABLE IF EXISTS theme;
CREATE TABLE theme (
    theme_id INTEGER AUTO_INCREMENT COMMENT'theme_id is reference id of theme table',
    theme_name VARCHAR(100) COMMENT'theme name of theme table',
    theme_description VARCHAR(300) COMMENT'theme description of theme table',
    is_active bit(1) COMMENT'theme is active ',
    created_time TIMESTAMP null COMMENT 'record created time',
    created_by varchar(150) COMMENT 'record created name',
    last_modified_date TIMESTAMP null COMMENT 'last record modified time',
    last_modified_by varchar(150)  COMMENT 'last record modified name',
	PRIMARY KEY(theme_id)
);


DROP TABLE IF EXISTS group_circular;
    create table group_circular(
    group_circular_id INTEGER AUTO_INCREMENT COMMENT 'Unique identifier for each group_circular',
    comments_on_its_applicability_to_business varchar(255)COMMENT 'COMMENT on its applicability to business of group circular',
    legal_implications_in_case_of_non_compliance varchar(255) COMMENT 'legal implications in case of non-compliance of group circular',
    amount_of_financial_penalties_on_non_compliance varchar(255) COMMENT 'amount of financial penalties on non-compliance of group circular',
    group_circular_description varchar(255)  COMMENT ' description of   group circular',
    group_circular_name varchar(255)  COMMENT 'name of group circular',
    is_active bit  COMMENT 'name of group circular',
    is_mandatory bit ,
	department_id int COMMENT' department_id is reference id of organisation table' ,
	organisation_id int COMMENT' organisation_id is reference id of organisation table',
    scope varchar(100) COMMENT 'scope of process group_circular',
    theme_id integer COMMENT' theme_id  of  is reference id of theme table',
    created_time datetime(6) COMMENT 'record created time',
    created_by varchar(150) COMMENT 'record created by',
    last_modified_date datetime(6) COMMENT 'last record modified time',
    last_modified_by varchar(150) COMMENT 'last record modified by',
    primary key (group_circular_id),
    FOREIGN KEY (organisation_id) REFERENCES organisation (organisation_id),
    FOREIGN KEY (theme_id) REFERENCES theme (theme_id)
    );

DROP TABLE IF EXISTS group_circular_audit;
    create table group_circular_audit (
        group_circular_id INTEGER,
        created_time datetime(6),
        created_by varchar(255),
        last_modified_date datetime(6),
        last_modified_by varchar(255),
        comments_on_its_applicability_to_business varchar(255),
        legal_implications_in_case_of_non_compliance varchar(255),
        amount_of_financial_penalties_on_non_compliance varchar(255),
        group_circular_description varchar(255),
        group_circular_name varchar(255),
        is_active bit,
        is_mandatory bit,
        organisation_id integer,
        department_id int,
        scope varchar(100),
        theme_id integer,
        revision_id int NOT NULL,
        revision_type tinyint DEFAULT NULL,
        PRIMARY KEY(group_circular_id, revision_id),
        FOREIGN KEY (revision_id) REFERENCES revision_info(rev_id)
  );


DROP TABLE IF EXISTS circular;
create table circular (
    circular_id INTEGER AUTO_INCREMENT COMMENT 'Unique identifier for each circular',
    circular_name varchar(255) COMMENT 'circular name of circular',
    circular_no varchar(255) COMMENT 'circular number of circular',
    group_circular_id integer COMMENT'group circular id is reference id of group circular',
    brief_about_it varchar(255) COMMENT 'brief about it of circular',
    external_regulations varchar(255) COMMENT 'external regulations of circular',
    internal_policy varchar(255) COMMENT 'internal policy of circular',
    issuing_authority varchar(255) COMMENT 'issuing authority of circular',
    organisation_id integer COMMENT 'organisation id is reference id of organisation',
--    department_id int COMMENT 'organisation id is reference id of organisation',
    circular_status varchar(20) COMMENT 'status of circular',
    parent_circular_id integer COMMENT 'parent circular id of circular',
    creator_notes varchar(255) COMMENT 'creator notes of circular',
    validator_notes varchar(255) COMMENT 'validator notes of circular',
    circular_serial_no varchar(255) COMMENT 'circular serial no of circular',
    new_circular_date varchar(255) COMMENT 'new circular date no of circular',
     is_active bit  COMMENT  'is circular active or not',
    created_time TIMESTAMP null COMMENT 'record created time',
    created_by varchar(150) COMMENT 'record created by',
    last_modified_date TIMESTAMP COMMENT 'last record modified time',
    last_modified_by varchar(150) COMMENT 'last record modified by',
     PRIMARY KEY(circular_id) COMMENT'circular_id is  unique identifier of circular table',
    FOREIGN KEY (group_circular_id) REFERENCES group_circular (group_circular_id) ,
    FOREIGN KEY (organisation_id) REFERENCES organisation (organisation_id)
)COMMENT='Table to store information about the circular';

DROP TABLE IF EXISTS circular_audit;
create table circular_audit (
    circular_id integer ,
    created_time datetime(6),
    created_by varchar(255),
    last_modified_date datetime(6),
    last_modified_by varchar(255),
    circular_name varchar(255),
    circular_no varchar(255),
    group_circular_id integer,
    brief_about_it varchar(255),
    external_regulations varchar(255),
    internal_policy varchar(255),
    is_active bit,
    issuing_authority varchar(255),
    organisation_id integer,
--    department_id int,
    circular_status varchar(20),
    revision_id int NOT NULL,
    revision_type tinyint DEFAULT NULL,
    parent_circular_id integer,
    creator_notes varchar(255),
    validator_notes varchar(255),
    circular_serial_no varchar(255),
    new_circular_date varchar(255),
PRIMARY KEY(circular_id, revision_id),
FOREIGN KEY (revision_id) REFERENCES revision_info(rev_id)
);



DROP TABLE IF EXISTS attachment;
CREATE TABLE attachment (
     attachment_id INTEGER  AUTO_INCREMENT COMMENT'attachment_id is unique identifier for attachment  table',
     reference_id INTEGER COMMENT'reference id is respective id''s of reference table' ,
     reference_type VARCHAR(100) COMMENT 'reference type is  respective type of reference table',
     attachment_name VARCHAR(300) COMMENT'attachment name of attachment table ',
     attachment_path VARCHAR(300) COMMENT'attachment path of attachment table ',
    is_active bit(1) COMMENT 'event description of the notification setup',
    created_time datetime(1) COMMENT 'record created time',
    created_by varchar(150) COMMENT 'record created name',
    last_modified_date datetime(1) COMMENT 'last record modified time',
    last_modified_by varchar(150)  COMMENT 'last record modified name',
     PRIMARY KEY(attachment_id)
);

DROP TABLE IF EXISTS attachment_audit;
CREATE TABLE attachment_audit (
     attachment_id INTEGER  AUTO_INCREMENT,
     reference_id INTEGER,
     reference_type VARCHAR(100),
     attachment_name VARCHAR(300) ,
     attachment_path VARCHAR(300) ,
     is_active bit(1),
     created_by VARCHAR(50),
     created_time TIMESTAMP null,
     last_modified_by VARCHAR(50),
     last_modified_date TIMESTAMP null,
     revision_id int NOT NULL,
     revision_type tinyint DEFAULT NULL,
     PRIMARY KEY(attachment_id,revision_id),
     FOREIGN KEY (revision_id) REFERENCES revision_info(rev_id)
);

DROP TABLE IF EXISTS regulation;
    create table regulation (
    regulation_id integer not null auto_increment COMMENT' regulation_id is reference id of regulation table',
    circular_id integer COMMENT' circular_id is reference id of circular table',
    regulation_description varchar(3000) COMMENT'regulation is reference id of process table',
     is_active bit  COMMENT  'is regulation active or not',
    created_time TIMESTAMP null COMMENT 'record created time',
    created_by varchar(150) COMMENT 'record created by',
    last_modified_date TIMESTAMP COMMENT 'last record modified time',
    last_modified_by varchar(150) COMMENT 'last record modified by',
    primary key (regulation_id),
    FOREIGN KEY (circular_id) REFERENCES circular(circular_id)
 );


 DROP TABLE IF EXISTS regulation_audit;
    create table regulation_audit (
    regulation_id integer not null auto_increment,
    circular_id integer,
    regulation_description varchar(255),
    is_active bit,
    created_time TIMESTAMP,
    created_by varchar(255),
    last_modified_date TIMESTAMP,
    last_modified_by varchar(255),
    revision_id int NOT NULL,
    revision_type tinyint DEFAULT NULL,
    PRIMARY KEY(regulation_id,revision_id),
    FOREIGN KEY (revision_id) REFERENCES revision_info(rev_id)
  );

DROP TABLE IF EXISTS token_generator;
create table token_generator (
    token_id integer not null auto_increment COMMENT' token_id is reference id of token generator table',
     is_active bit  COMMENT  'is token generator active or not',
    created_time TIMESTAMP null COMMENT 'record created time',
    created_by varchar(150) COMMENT 'record created by',
    last_modified_date TIMESTAMP COMMENT 'last record modified time',
    last_modified_by varchar(150) COMMENT 'last record modified by',
    token_sequence integer COMMENT 'token sequence of token generator table',
    token_name varchar(150) COMMENT 'token name of token generator table',
    token_prefix varchar(20)COMMENT 'token prefix of token generator table',
    token_separator varchar(10) COMMENT 'token separator of token generator table',
    primary key (token_id)
);

insert into token_generator(token_name, token_prefix, token_separator, token_sequence, is_active)
values('PROCESS', 'P', ".", 0, true);
insert into token_generator(token_name, token_prefix, token_separator, token_sequence, is_active)
values('CIRCULAR', 'CR', ".", 0, true);
insert into token_generator(token_name, token_prefix, token_separator, token_sequence, is_active)
values('RISK', 'R', ".", 0, true);
insert into token_generator(token_name, token_prefix, token_separator, token_sequence, is_active)
values('CONTROL', 'C', ".", 0, true);
insert into token_generator(token_name, token_prefix, token_separator, token_sequence, is_active)
values('INCIDENT', 'I', ".", 0, true);
insert into token_generator(token_name, token_prefix, token_separator, token_sequence, is_active)
values('BREACH', 'BR', ".", 0, true);
insert into token_generator(token_name, token_prefix, token_separator, token_sequence, is_active)
values('RCSA', 'RCSA', ".", 0, true);
insert into token_generator(token_name, token_prefix, token_separator, token_sequence, is_active)
values('CRA', 'CRA', ".", 0, true);
insert into token_generator(token_name, token_prefix, token_separator, token_sequence, is_active)
values('SCA', 'SCA', ".", 0, true);
insert into token_generator(token_name, token_prefix, token_separator, token_sequence, is_active)
values('KRI', 'KRI', ".", 0, true);
insert into token_generator(token_name, token_prefix, token_separator, token_sequence, is_active)
values('SCENARIO', 'SC', ".", 0, true);


DROP TABLE IF EXISTS configurable_master;
CREATE TABLE configurable_master (
    configurable_id INTEGER AUTO_INCREMENT COMMENT 'unique identification  of configurable master table',
    configurable_key VARCHAR(250) COMMENT 'configurable_key of configurable master table',
    configurable_value VARCHAR(400) COMMENT 'configurable_value of configurable master table',
    parent_configurable_id INTEGER  COMMENT 'self referencing id of configurable master table',
	organisation_id int COMMENT' organisation_id is reference id of organisation table',
    is_active bit(1) COMMENT 'is active of the configurable master table',
    created_time datetime(1) COMMENT 'record created time',
    created_by varchar(150) COMMENT 'record created name',
    last_modified_date datetime(1) COMMENT 'last record modified time',
    last_modified_by varchar(150)  COMMENT 'last record modified name',
    primary key (configurable_id)
);


DROP TABLE IF EXISTS process_product_mapping;
CREATE TABLE process_product_mapping (
    process_product_mapping_id INTEGER  AUTO_INCREMENT COMMENT 'Unique identifier for each user department mapping',
    process_id int COMMENT 'process id is reference id of process table',
    product_id int COMMENT 'product id is reference id of product table',
    circular_id int COMMENT 'circular id is reference id of circular table',
    created_time datetime(1) COMMENT 'record created time',
    created_by varchar(150) COMMENT 'record created by',
    last_modified_date datetime(1) COMMENT 'last record modified time',
    last_modified_by varchar(150)  COMMENT 'last record modified by',
	PRIMARY KEY(process_product_mapping_id)
);

DROP TABLE IF EXISTS process_product_mapping_audit;
CREATE TABLE process_product_mapping_audit (
    process_product_mapping_id INTEGER  AUTO_INCREMENT,
    process_id integer,
    product_id integer,
    circular_id integer ,
    created_by VARCHAR(50),
    created_time TIMESTAMP null,
    last_modified_by VARCHAR(50),
    last_modified_date TIMESTAMP null,
    revision_id int NOT NULL,
    revision_type tinyint DEFAULT NULL,
	PRIMARY KEY(process_product_mapping_id,revision_id),
    FOREIGN KEY (revision_id) REFERENCES revision_info(rev_id)
);



DROP TABLE IF EXISTS risk;
CREATE TABLE risk (
    risk_id INTEGER AUTO_INCREMENT COMMENT 'Unique identifier for each user department mapping',
    level1_basel_business_line VARCHAR(250) COMMENT 'level1_basel_business_line of risk table',
    level2_basel_business_line VARCHAR(250) COMMENT 'level2_basel_business_line of risk table',
    level1_event_category VARCHAR(250) COMMENT 'level1_event_category of risk table',
    level2_event_category VARCHAR(250) COMMENT 'level2_event_category of risk table',
    risk_description VARCHAR(150) COMMENT 'risk_description of risk table',
    risk_category VARCHAR(200) COMMENT 'risk_category of risk table',
    risk_sub_category VARCHAR(200) COMMENT 'risk_sub_category of risk table',
    risk_owner VARCHAR(200) COMMENT 'risk_owner of risk table',
    frequency VARCHAR(200) COMMENT 'frequency of risk table',
    risk_number VARCHAR(200) COMMENT 'risk_number of risk table',
    internal_activity_mapping VARCHAR(200)  COMMENT 'internal_activity_mapping of risk table',
    risk_probability VARCHAR(200) COMMENT 'risk_probability of risk table',
    risk_severity VARCHAR(200) COMMENT 'risk_severity of risk table',
    is_active bit(1) COMMENT'RISK record is active',
    created_time datetime(1) COMMENT 'record created time',
    created_by varchar(150) COMMENT 'record created name',
    last_modified_date datetime(1) COMMENT 'last record modified time',
    last_modified_by varchar(150)  COMMENT 'last record modified name',
    primary key (risk_id)
);


DROP TABLE IF EXISTS risk_audit;
CREATE TABLE risk_audit (
    risk_id INTEGER AUTO_INCREMENT ,
    level1_basel_business_line VARCHAR(250),
    level2_basel_business_line VARCHAR(250),
    level1_event_category VARCHAR(250),
    level2_event_category VARCHAR(250),
    risk_description VARCHAR(150),
    risk_category VARCHAR(200),
    risk_sub_category VARCHAR(200),
    risk_owner VARCHAR(200),
    frequency VARCHAR(200),
    risk_number VARCHAR(200),
    internal_activity_mapping VARCHAR(200),
    risk_probability VARCHAR(200),
    risk_severity VARCHAR(200),
    inherent_risk_rating VARCHAR(200),
    residual_risk_rating VARCHAR(200),
--    residual_risk_category VARCHAR(200),
--    financial_reporting_assertions VARCHAR(200),
--    risk_weightage VARCHAR(100),
    is_active bit,
    created_time datetime(1),
    created_by varchar(255),
    last_modified_date datetime(1),
    last_modified_by varchar(255),
    revision_id int NOT NULL,
    revision_type tinyint DEFAULT NULL,
    primary key (risk_id,revision_id),
    FOREIGN KEY (revision_id) REFERENCES revision_info(rev_id)
);


DROP TABLE IF EXISTS control_master;
create table control_master (
control_id INTEGER AUTO_INCREMENT COMMENT 'Unique identifier for each control master',
control_description TEXT COMMENT'control description of control master',
control_owner VARCHAR(100) COMMENT'control owner of control master',
control_frequency VARCHAR(50)  COMMENT'control_frequency of control master',
level_of_detection VARCHAR(200) COMMENT'level_of_detection of control master',
level_of_review VARCHAR(200) COMMENT'level_of_review of control master',
level_of_automation VARCHAR(200) COMMENT'level_of_automation of control master',
coso_component VARCHAR(50) COMMENT 'coso component of control master',
control_number VARCHAR(50) COMMENT 'control number of control master',
is_active bit(1) COMMENT'control master record is active',
created_time datetime(1) COMMENT 'record created time',
created_by varchar(150) COMMENT 'record created name',
last_modified_date datetime(1) COMMENT 'last record modified time',
last_modified_by varchar(150)  COMMENT 'last record modified name',
PRIMARY KEY(control_id)
)COMMENT='Table to store information about the control master';

DROP TABLE IF EXISTS control_master_audit;
create table control_master_audit (
   control_id INTEGER AUTO_INCREMENT,
   control_category VARCHAR(100),
   control_description TEXT,
   control_owner VARCHAR(100),
   control_frequency VARCHAR(50),
   level_of_detection VARCHAR(200),
   level_of_review VARCHAR(200),
   level_of_automation VARCHAR(200),
   coso_component VARCHAR(50),
   control_number VARCHAR(50),
   is_active bit,
   created_time datetime(1),
   created_by varchar(255),
   last_modified_date datetime(1),
   last_modified_by varchar(255),
   revision_id int NOT NULL,
   revision_type tinyint DEFAULT NULL,
   PRIMARY KEY(control_id,revision_id),
   FOREIGN KEY (revision_id) REFERENCES revision_info(rev_id)
);

DROP TABLE IF EXISTS user_department_mapping;
CREATE TABLE user_department_mapping (
    user_department_mapping_id INTEGER  AUTO_INCREMENT COMMENT 'Unique identifier for each user department mapping',
    user_id int COMMENT 'user id  is reference id of  user profile table',
    department_id int COMMENT  ' department_id is reference id of organisation table',
    is_active bit(1)  COMMENT 'user department mapping is active',
    created_time datetime(1) COMMENT 'record created time',
    created_by varchar(150) COMMENT 'record created name',
    last_modified_date datetime(1) COMMENT 'last record modified time',
    last_modified_by varchar(150)  COMMENT 'last record modified name',
    PRIMARY KEY(user_department_mapping_id),
    FOREIGN KEY (user_id) REFERENCES user_profile (user_id) ,
	FOREIGN KEY (department_id) REFERENCES organisation (organisation_id)
)COMMENT='Table to store information about the user department mapping';

DROP TABLE IF EXISTS user_organisation_mapping;
CREATE TABLE user_organisation_mapping (
    user_organisation_mapping_id INTEGER  AUTO_INCREMENT COMMENT 'Unique identifier for each user department mapping',
    user_id int COMMENT 'user id of the user organisation mapping',
    organisation_id int COMMENT 'organisation id of the user department mapping',
    is_active bit(1)  COMMENT 'user organisation mapping is active',
    created_time datetime(1) COMMENT 'record created time',
    created_by varchar(150) COMMENT 'record created name',
    last_modified_date datetime(1) COMMENT 'last record modified time',
    last_modified_by varchar(150)  COMMENT 'last record modified name',
    PRIMARY KEY(user_organisation_mapping_id),
    FOREIGN KEY (user_id) REFERENCES user_profile (user_id),
	FOREIGN KEY (organisation_id) REFERENCES organisation (organisation_id)
)COMMENT='Table to store information about the user organisation mapping';

DROP TABLE IF EXISTS user_organisation_mapping_audit;
CREATE TABLE user_organisation_mapping_audit (
    user_organisation_mapping_id INTEGER  AUTO_INCREMENT COMMENT 'Unique identifier for each user department mapping',
    user_id int COMMENT 'user id of the user organisation mapping',
    organisation_id int COMMENT 'organisation id of the user department mapping',
    is_active bit(1)  COMMENT 'user organisation mapping is active',
    created_time datetime(1) COMMENT 'record created time',
    created_by varchar(150) COMMENT 'record created name',
    last_modified_date datetime(1) COMMENT 'last record modified time',
    last_modified_by varchar(150)  COMMENT 'last record modified name',
    revision_id int NOT NULL,
    revision_type tinyint DEFAULT NULL,
    PRIMARY KEY(user_organisation_mapping_id,revision_id),
    FOREIGN KEY (revision_id) REFERENCES revision_info(rev_id)
);


DROP TABLE IF EXISTS notification_setup;
CREATE TABLE notification_setup (
    notification_id INTEGER AUTO_INCREMENT COMMENT 'Unique identifier for each notification setup',
    e_user_id VARCHAR(200) COMMENT 'email user id of the notification setup',
    e_from_email VARCHAR(200) COMMENT 'from email description of the notification setup',
    e_password VARCHAR(200) COMMENT 'email password of the notification setup',
    e_host VARCHAR(200) COMMENT 'email host of the notification setup',
    e_port VARCHAR(200) COMMENT 'email port of the notification setup',
    e_is_ssl bit(1) COMMENT 'ssl required of the notification setup',
    e_ssl_trust VARCHAR(200) COMMENT 'ssl trust required  of the notification setup',
    e_key VARCHAR(200) COMMENT 'email key  of the notification setup',
    e_opt_user_id VARCHAR(200) COMMENT 'otp type email user id for sending immediate mail of the notification setup',
    e_opt_password VARCHAR(200) COMMENT 'otp type email user password  of the notification setup',
    e_otp_from_email VARCHAR(200) COMMENT 'event description of the notification setup',
    param1_label VARCHAR(200) COMMENT 'extra parameter setup label of the notification setup',
    param1_value VARCHAR(200) COMMENT 'extra parameter setup value of the notification setup',
    e_adapter_class VARCHAR(200) COMMENT 'configure adapter class with fully qualified name of the notification setup',
    is_active bit(1) COMMENT 'event description of the notification setup',
    created_time datetime(1) COMMENT 'record created time',
    created_by varchar(150) COMMENT 'record created name',
    last_modified_date datetime(1) COMMENT 'last record modified time',
    last_modified_by varchar(150)  COMMENT 'last record modified name',
    primary key (notification_id)
)COMMENT='Table to store information about the notification event';

insert into notification_setup(e_user_id, e_from_email, e_password, e_host, e_port, e_is_ssl, e_ssl_trust, e_key, is_active)values
('invest4edu@gmail.com', 'invest4edu@gmail.com', 'nttqwyylixtzpwpt', 'smtp.gmail.com', '587', false, "", 'Complisutras', true);

DROP TABLE IF EXISTS notification_event_master;
CREATE TABLE notification_event_master (
    event_master_id INTEGER AUTO_INCREMENT COMMENT 'Unique identifier for each notification event',
    event_name VARCHAR(200) COMMENT 'event name of the notification event',
    event_description VARCHAR(500) COMMENT 'event description of the notification event',
    email_subject VARCHAR(300) COMMENT 'event description of the notification event',
    email_template VARCHAR(400) COMMENT 'event description of the notification event',
    is_email_required bit(1) COMMENT 'is email required of the notification event',
    is_active bit(1) COMMENT 'notification event record is active',
    created_time datetime(1) COMMENT 'record created time',
    created_by varchar(150) COMMENT 'record created name',
    last_modified_date datetime(1) COMMENT 'last record modified time',
    last_modified_by varchar(150)  COMMENT 'last record modified name',
    primary key (event_master_id)
)COMMENT='Table to store information about the notification event';

--insert into notification_event_master(event_name, event_description, is_email_required, is_active) values ("RESET PASSWORD", "send password to user", true, true);
--insert into notification_event_master(event_name, event_description, is_email_required, is_active) values ("KRI REMINDER", "send mail to kri user", true, true);
--insert into notification_event_master(event_name, event_description, is_email_required, is_active) values ("KRI REMINDER", "send mail to kri user", true, true);

DROP TABLE IF EXISTS email_template_master;
CREATE TABLE email_template_master (
    email_template_id INTEGER AUTO_INCREMENT COMMENT 'Unique identifier for each email template' ,
    event_master_id INTEGER COMMENT 'Reference to the event master',
    email_subject VARCHAR(200) COMMENT 'email subject of the template',
    email_template VARCHAR(500) COMMENT 'email template of the template master',
    created_time datetime(1) COMMENT 'record created time',
    created_by varchar(150) COMMENT 'record created name',
    last_modified_date datetime(1) COMMENT 'last record modified time',
    last_modified_by varchar(150) COMMENT 'last record modified name',
    primary key (email_template_id),
    FOREIGN KEY (event_master_id) REFERENCES notification_event_master(event_master_id)
)COMMENT='Table to store information about the email template';

insert into email_template_master(event_master_id, email_subject, email_template) values(1, "RESET PASSWORD", "Your Password is {#password#}");
insert into email_template_master(event_master_id, email_subject, email_template) values(2, "KRI REMINDER", "kri");
insert into email_template_master(event_master_id, email_subject, email_template) values(3, "RCSA PUBLISHED", "RCSA");


DROP TABLE IF EXISTS risk_mapping;
CREATE TABLE risk_mapping (
    risk_mapping_id INTEGER  AUTO_INCREMENT COMMENT 'Unique identifier for each risk mapping' ,
    risk_id int COMMENT 'risk id is reference id of risk table',
    process_id  int COMMENT 'process id is reference id of process table',
    sub_process_id int COMMENT 'sub process id is reference id of sub process table',
    circular_id int COMMENT 'circular id is reference id of circular table',
    regulation_id int COMMENT 'regulation id is reference id of regulation table',
    is_active bit(1) COMMENT 'is mapping active or not',
    created_time datetime(1) COMMENT 'record created time',
    created_by varchar(150) COMMENT 'record created name',
    last_modified_date datetime(1) COMMENT 'last record modified time',
    last_modified_by varchar(150) COMMENT 'last record modified name',
    PRIMARY KEY(risk_mapping_id)
) COMMENT='Table to store information about the risk and process or circular mapping';



DROP TABLE IF EXISTS risk_control_mapping;
CREATE TABLE risk_control_mapping (
    risk_control_mapping_id INTEGER  AUTO_INCREMENT COMMENT 'Unique identifier for each risk_control_mapping ' ,
    risk_mapping_id int COMMENT'risk mapping id is reference id of risk mapping table',
    control_id int COMMENT 'Reference to the control master',
    is_active bit COMMENT 'is risk_control_mapping active or not',
    created_by VARCHAR(50) COMMENT 'record created name' ,
    created_time TIMESTAMP null COMMENT 'record created time',
    last_modified_by VARCHAR(50) COMMENT 'last record modified name',
    last_modified_date TIMESTAMP null COMMENT 'last record modified time',
    PRIMARY KEY(risk_control_mapping_id) ,
    FOREIGN KEY (risk_mapping_id) REFERENCES risk_mapping (risk_mapping_id),
    FOREIGN KEY (control_id) REFERENCES control_master (control_id)
)COMMENT='Table to store information about the risk control relation';

DROP TABLE IF EXISTS risk_control_mapping_audit;
CREATE TABLE risk_control_mapping_audit(
    risk_control_mapping_id INTEGER  AUTO_INCREMENT,
    risk_mapping_id int,
    control_id int,
    is_active bit(1),
    status VARCHAR(20),
    creator_notes VARCHAR(20),
    validator_notes VARCHAR(20),
    created_by VARCHAR(50),
    created_time TIMESTAMP null,
    last_modified_by VARCHAR(50),
    last_modified_date TIMESTAMP null,
    revision_id int NOT NULL,
    revision_type tinyint DEFAULT NULL,
    PRIMARY KEY(risk_control_mapping_id,revision_id),
    FOREIGN KEY (revision_id) REFERENCES revision_info(rev_id)
);

DROP TABLE IF EXISTS breach;
CREATE TABLE breach (
breach_id INTEGER  AUTO_INCREMENT COMMENT 'Unique identifier for each breach table',
breach_owner varchar(300) COMMENT 'breach owner of breach table',
organisation_id INTEGER COMMENT 'organisation id is reference id of organisation table',
organisation_type varchar(30) COMMENT 'organisation type of organisation table',
internal_business_line varchar(300) COMMENT 'internal_business_line of breach table',
date_of_breach TIMESTAMP COMMENT 'date_of_breach of breach table',
time_of_breach TIMESTAMP COMMENT 'time_of_breach of breach table',
reported_date TIMESTAMP COMMENT 'reported_date of breach table',
source_of_breach varchar(300) COMMENT 'source_of_breach of breach table',
level1_risk_category varchar(300) COMMENT 'level1_risk_category of breach table',
level2_risk_category varchar(300) COMMENT 'level2_risk_category of breach table',
brief_description varchar(300) COMMENT 'brief_description of breach table',
detailed_description varchar(1000) COMMENT 'detailed_description of breach table',
regulation_policy varchar(300) COMMENT 'regulation_policy of breach table',
category varchar(300) COMMENT 'category of breach table',
severity varchar(300) COMMENT 'severity of breach table',
actual_loss varchar(300) COMMENT 'actual_loss of breach table',
estimated_loss varchar(300) COMMENT 'estimated_loss of breach table',
non_functional_impact varchar(300) COMMENT 'non_functional_impact of breach table',
root_cause varchar(300) COMMENT 'root_cause of breach table',
contributing_factor varchar(300) COMMENT 'contributing_factor of breach table',
creator_comment varchar(300) COMMENT 'creator_comment of breach table',
acceptor_comment varchar(300)  COMMENT 'acceptor_comment of breach table',
remediater_comment varchar(300)  COMMENT 'remediater_comment of breach table',
approver_comment varchar(300) COMMENT 'approver_comment of breach table',
rejector_comment varchar(300) COMMENT 'rejector_comment of breach table',
status varchar(30)  COMMENT 'status of breach table',
breach_serial_number varchar(30)  COMMENT 'breach_serial_number of breach table',
breach_attachment_path varchar(500)  COMMENT 'breach_attachment_path of breach table',
risk_id INTEGER COMMENT 'risk id is reference id of risk table',
risk_mapping_id INTEGER COMMENT 'risk mapping id is reference id of risk mapping table',
is_active bit(1) COMMENT 'is breach active or not',
created_by VARCHAR(50) COMMENT 'record created name' ,
created_time TIMESTAMP null COMMENT 'record created time',
last_modified_by VARCHAR(50) COMMENT 'last record modified name',
last_modified_date TIMESTAMP null COMMENT 'last record modified time',
PRIMARY KEY(breach_id)
)COMMENT='Table to store information about the breach';



DROP TABLE IF EXISTS breach_audit;
CREATE TABLE breach_audit (
breach_id INTEGER  AUTO_INCREMENT COMMENT 'Unique identifier for each breach table',
breach_owner varchar(300) COMMENT 'breach owner of breach table',
organisation_id INTEGER COMMENT 'organisation id is reference id of organisation table',
organisation_type varchar(30) COMMENT 'organisation type of organisation table',
internal_business_line varchar(300) COMMENT 'internal_business_line of breach table',
date_of_breach TIMESTAMP COMMENT 'date_of_breach of breach table',
time_of_breach TIMESTAMP COMMENT 'time_of_breach of breach table',
reported_date TIMESTAMP COMMENT 'reported_date of breach table',
source_of_breach varchar(300) COMMENT 'source_of_breach of breach table',
level1_risk_category varchar(300) COMMENT 'level1_risk_category of breach table',
level2_risk_category varchar(300) COMMENT 'level2_risk_category of breach table',
brief_description varchar(300) COMMENT 'brief_description of breach table',
detailed_description varchar(1000) COMMENT 'detailed_description of breach table',
regulation_policy varchar(300) COMMENT 'regulation_policy of breach table',
category varchar(300) COMMENT 'category of breach table',
severity varchar(300) COMMENT 'severity of breach table',
actual_loss varchar(300) COMMENT 'actual_loss of breach table',
estimated_loss varchar(300) COMMENT 'estimated_loss of breach table',
non_functional_impact varchar(300) COMMENT 'non_functional_impact of breach table',
root_cause varchar(300) COMMENT 'root_cause of breach table',
contributing_factor varchar(300) COMMENT 'contributing_factor of breach table',
creator_comment varchar(300) COMMENT 'creator_comment of breach table',
acceptor_comment varchar(300)  COMMENT 'acceptor_comment of breach table',
remediater_comment varchar(300)  COMMENT 'remediater_comment of breach table',
approver_comment varchar(300) COMMENT 'approver_comment of breach table',
rejector_comment varchar(300) COMMENT 'rejector_comment of breach table',
status varchar(30)  COMMENT 'status of breach table',
breach_serial_number varchar(30)  COMMENT 'breach_serial_number of breach table',
breach_attachment_path varchar(500)  COMMENT 'breach_attachment_path of breach table',
risk_id INTEGER COMMENT 'risk id is reference id of risk table',
risk_mapping_id INTEGER COMMENT 'risk mapping id is reference id of risk mapping table',
is_active bit(1) COMMENT 'is breach active or not',
created_by VARCHAR(50) COMMENT 'record created name' ,
created_time TIMESTAMP null COMMENT 'record created time',
last_modified_by VARCHAR(50) COMMENT 'last record modified name',
last_modified_date TIMESTAMP null COMMENT 'last record modified time',
revision_id int NOT NULL,
revision_type tinyint DEFAULT NULL,
PRIMARY KEY(breach_id,revision_id),
FOREIGN KEY (revision_id) REFERENCES revision_info(rev_id)
)COMMENT='Table to store information about the breach';



DROP TABLE IF EXISTS action;
CREATE TABLE action (
action_id INTEGER  AUTO_INCREMENT COMMENT 'Unique identifier for each action table ' ,
immediate_action_taken TEXT  COMMENT 'immediate_action_taken of action table',
corrective_action_taken TEXT COMMENT 'corrective_action_taken of action table',
responsible_person TEXT COMMENT 'responsible_person of action table',
followup varchar(500) COMMENT 'followup of action table',
action_description varchar(500) COMMENT 'action description of action table',
review_date TIMESTAMP COMMENT 'review_date of action table',
internal_reporting bit(1)COMMENT 'internal_reporting of action table',
external_reporting bit(1) COMMENT 'actual_loss of action table',
stake_holder_reporting bit(1) COMMENT 'actual_loss of action table',
action_attachment_path varchar(500) COMMENT 'actual_loss of action table',
breach_id INTEGER COMMENT 'breach id is reference id of breach table',
is_active bit(1) COMMENT 'is action active or not',
PRIMARY KEY(action_id)
)COMMENT='Table to store information about the action';


DROP TABLE IF EXISTS action_audit;
CREATE TABLE action_audit (
action_id INTEGER  AUTO_INCREMENT COMMENT 'Unique identifier for each action table ' ,
immediate_action_taken TEXT  COMMENT 'immediate_action_taken of action table',
corrective_action_taken TEXT COMMENT 'corrective_action_taken of action table',
responsible_person TEXT COMMENT 'responsible_person of action table',
followup varchar(500) COMMENT 'followup of action table',
action_description varchar(500) COMMENT 'action description of action table',
review_date TIMESTAMP COMMENT 'review_date of action table',
internal_reporting bit(1)COMMENT 'internal_reporting of action table',
external_reporting bit(1) COMMENT 'actual_loss of action table',
stake_holder_reporting bit(1) COMMENT 'actual_loss of action table',
action_attachment_path varchar(500) COMMENT 'actual_loss of action table',
breach_id INTEGER COMMENT 'breach id is reference id of breach table',
is_active bit(1) COMMENT 'is action active or not',
revision_id int NOT NULL,
revision_type tinyint DEFAULT NULL,
PRIMARY KEY(action_id,revision_id),
FOREIGN KEY (revision_id) REFERENCES revision_info(rev_id)
)COMMENT='Table to store information about the risk control relation';


DROP TABLE IF EXISTS risk_control_matrix;
CREATE TABLE risk_control_matrix (
risk_control_matrix_id INTEGER  AUTO_INCREMENT COMMENT 'Unique identifier for each risk_control_assessment ' ,
organisation_id INTEGER COMMENT 'organisation id is reference id of organisation table ' ,
product_id INTEGER COMMENT 'product id is reference id of product table',
process_id INTEGER  COMMENT 'process id is reference id of process table',
department_id INTEGER COMMENT 'department_id id is reference id of organisation table',
timeline TIMESTAMP COMMENT 'timeline of risk_control_assessment table',
status VARCHAR(20) COMMENT 'status of risk_control_assessment table',
assessment_initiation TIMESTAMP COMMENT 'assessment_initiation of risk_control_assessment table',
assessment_performed_on TIMESTAMP COMMENT 'assessment_performed_on of risk_control_assessment table',
attachment_path VARCHAR(200) COMMENT 'timeline of risk_control_assessment table',
notes VARCHAR(500) COMMENT 'timeline of risk_control_assessment table',
rcsa_serial_no  VARCHAR(200) COMMENT 'timeline of risk_control_assessment table',
organisation_residual_risk VARCHAR(200) COMMENT 'timeline of risk_control_assessment table',
organisation_residual_risk_interpretation VARCHAR(200) COMMENT 'timeline of risk_control_assessment table',
is_active bit(1) COMMENT 'is risk_control_matrix active or not',
created_by VARCHAR(50) COMMENT 'record created name' ,
created_time TIMESTAMP null COMMENT 'record created time',
last_modified_by VARCHAR(50) COMMENT 'last record modified name',
last_modified_date TIMESTAMP null COMMENT 'last record modified time',
assessment_start_year TIMESTAMP null COMMENT 'assessment performed start date',
assessment_end_year TIMESTAMP null COMMENT 'assessment performed end date',
rejection_notes TEXT COMMENT 'assessment rejection notes',
approver_notes TEXT COMMENT 'assessment approve notes',
PRIMARY KEY(risk_control_matrix_id)
);


DROP TABLE IF EXISTS risk_control_matrix_audit;
CREATE TABLE risk_control_matrix_audit (
risk_control_matrix_id INTEGER  AUTO_INCREMENT COMMENT 'Unique identifier for each risk_control_assessment ' ,
organisation_id INTEGER COMMENT 'organisation id is reference id of organisation table ' ,
product_id INTEGER COMMENT 'product id is reference id of product table',
process_id INTEGER  COMMENT 'process id is reference id of process table',
department_id INTEGER COMMENT 'department_id id is reference id of organisation table',
timeline TIMESTAMP COMMENT 'timeline of risk_control_assessment table',
status VARCHAR(20) COMMENT 'status of risk_control_assessment table',
assessment_initiation TIMESTAMP COMMENT 'assessment_initiation of risk_control_assessment table',
assessment_performed_on TIMESTAMP COMMENT 'assessment_performed_on of risk_control_assessment table',
attachment_path VARCHAR(200) COMMENT 'timeline of risk_control_assessment table',
notes VARCHAR(500) COMMENT 'timeline of risk_control_assessment table',
rcsa_serial_no  VARCHAR(200) COMMENT 'timeline of risk_control_assessment table',
organisation_residual_risk VARCHAR(200) COMMENT 'timeline of risk_control_assessment table',
organisation_residual_risk_interpretation VARCHAR(200) COMMENT 'timeline of risk_control_assessment table',
is_active bit(1) COMMENT 'is risk_control_matrix active or not',
created_by VARCHAR(50) COMMENT 'record created name' ,
created_time TIMESTAMP null COMMENT 'record created time',
last_modified_by VARCHAR(50) COMMENT 'last record modified name',
last_modified_date TIMESTAMP null COMMENT 'last record modified time',
assessment_start_year TIMESTAMP null COMMENT 'assessment performed start date',
assessment_end_year TIMESTAMP null COMMENT 'assessment performed end date',
rejection_notes TEXT COMMENT 'assessment rejection notes',
approver_notes TEXT COMMENT 'assessment approve notes',
revision_id int NOT NULL,
revision_type tinyint DEFAULT NULL,
PRIMARY KEY(risk_control_matrix_id,revision_id),
FOREIGN KEY (revision_id) REFERENCES revision_info(rev_id)
);

DROP TABLE IF EXISTS risk_control_matrix_risk;
CREATE TABLE risk_control_matrix_risk (
risk_control_matrix_risk_id INTEGER  AUTO_INCREMENT COMMENT 'Unique identifier for each risk_control_matrix_risk',
risk_id INTEGER COMMENT 'risk_id is reference id of risk table',
process_id INTEGER COMMENT 'process_id is reference id of process table',
risk_probability VARCHAR(200) COMMENT 'risk_probability of risk_control_matrix_risk table ',
risk_severity VARCHAR(200) COMMENT 'risk_severity of risk_control_matrix_risk table ',
frequency VARCHAR(200) COMMENT 'frequency of risk_control_matrix_risk table ',
risk_control_matrix_id INTEGER COMMENT 'risk_control_matrix_id is reference id of risk_control_matrix table ',
residual_risk VARCHAR(200) COMMENT 'frequency of risk_control_matrix_risk table ',
notes TEXT  COMMENT 'notes of risk_control_matrix_risk table ',
residual_risk_interpretation VARCHAR(200)  COMMENT 'residual_risk_interpretation of risk_control_matrix_risk table ',
PRIMARY KEY(risk_control_matrix_risk_id)
);

DROP TABLE IF EXISTS risk_control_matrix_risk_audit;
CREATE TABLE risk_control_matrix_risk_audit (
risk_control_matrix_risk_id INTEGER  AUTO_INCREMENT ,
risk_id INTEGER,
risk_probability VARCHAR(200),
risk_severity VARCHAR(200),
frequency VARCHAR(200),
residual_risk VARCHAR(200),
notes TEXT,
residual_risk_interpretation VARCHAR(200),
risk_control_matrix_id INTEGER,
process_id INTEGER,
revision_id int NOT NULL,
revision_type tinyint DEFAULT NULL,
PRIMARY KEY(risk_control_matrix_risk_id,revision_id),
FOREIGN KEY (revision_id) REFERENCES revision_info(rev_id)
);


DROP TABLE IF EXISTS risk_control_matrix_control;
CREATE TABLE risk_control_matrix_control (
risk_control_matrix_control_id INTEGER AUTO_INCREMENT COMMENT 'Unique identifier for each risk_control_matrix_control',
control_id INTEGER COMMENT 'control_id is reference id of control table',
level_of_detection VARCHAR(200) COMMENT'level_of_detection of risk_control_matrix_control table',
level_of_review VARCHAR(200) COMMENT'level_of_review of risk_control_matrix_control table',
level_of_automation VARCHAR(200) COMMENT'level_of_automation of risk_control_matrix_control table',
control_frequency VARCHAR(200) COMMENT'control_frequency of risk_control_matrix_control table',
performance_of_control INTEGER COMMENT'performance_of_control of risk_control_matrix_control table',
risk_control_matrix_risk_id INTEGER COMMENT'risk_control_matrix_risk_id is reference id of risk_control_matrix_risk table',
PRIMARY KEY(risk_control_matrix_control_id)
);

DROP TABLE IF EXISTS risk_control_matrix_control_audit;
CREATE TABLE risk_control_matrix_control_audit (
risk_control_matrix_control_id INTEGER AUTO_INCREMENT ,
control_id INTEGER ,
level_of_detection VARCHAR(200),
level_of_review VARCHAR(200),
level_of_automation VARCHAR(200),
control_frequency VARCHAR(200),
performance_of_control INTEGER,
risk_control_matrix_risk_id INTEGER ,
revision_id int NOT NULL,
revision_type tinyint DEFAULT NULL,
PRIMARY KEY(risk_control_matrix_control_id,revision_id),
FOREIGN KEY (revision_id) REFERENCES revision_info(rev_id)
);

DROP TABLE IF EXISTS residual_risk_rating;
CREATE TABLE residual_risk_rating (
residual_risk_rating_id INTEGER AUTO_INCREMENT COMMENT'Unique identifier for each residual_risk_rating table',
interpreting_residual_risk VARCHAR(100) COMMENT'interpreting_residual_risk of residual_risk_rating table',
score INTEGER COMMENT'score of residual_risk_rating table',
score_operator VARCHAR(200) COMMENT'score_operator of residual_risk_rating table',
weights VARCHAR(200) COMMENT'weights of residual_risk_rating table',
weights_in_decimal DECIMAL(10,2) COMMENT'weights_in_decimal of residual_risk_rating table',
aggregate_residual_risk_score_min INTEGER COMMENT'aggregate_residual_risk_score_min of residual_risk_rating table',
aggregate_residual_risk_score_max INTEGER COMMENT'aggregate_residual_risk_score_max of residual_risk_rating table',
aggregate_residual_risk_score_min_operator VARCHAR(200) COMMENT'aggregate_residual_risk_score_min_operator of residual_risk_rating table',
aggregate_residual_risk_score_max_operator VARCHAR(200) COMMENT'aggregate_residual_risk_score_max_operator of residual_risk_rating table',
enterprise_risk_rating_interpretation VARCHAR(200) COMMENT'enterprise_risk_rating_interpretation of residual_risk_rating table',
enterprise_risk_rating_min INTEGER COMMENT'enterprise_risk_rating_min of residual_risk_rating table',
enterprise_risk_rating_max INTEGER COMMENT'enterprise_risk_rating_max of residual_risk_rating table',
PRIMARY KEY(residual_risk_rating_id)
);


INSERT INTO residual_risk_rating (interpreting_residual_risk, score, score_operator,weights, weights_in_decimal,
aggregate_residual_risk_score_min, aggregate_residual_risk_score_max, aggregate_residual_risk_score_min_operator,
aggregate_residual_risk_score_max_operator,enterprise_risk_rating_interpretation,enterprise_risk_rating_min,enterprise_risk_rating_max)
VALUES
('Well Controlled', 1,'LTE' , 1, 0.01, null,5, null, 'LTE','Low',null,25),
('Meets expectation', 3.4, 'LTE' , 10, 0.1, 5,10, 'GT', 'LTE','Medium',25,50),
('Improvement needed (minor)',10,'LTE', 40, 0.4, 10,15, 'GT', 'LTE','High',50,100),
('Improvement needed (major)', 10,'GT', 80, 0.8,15,20, 'GT', 'LTE','Critical',100,120),
('No control',null,null, 100, 1, 20, null, 'GT', null,'Very Critical',120,null);


DROP TABLE IF EXISTS rcsa_result;
CREATE TABLE rcsa_result(
rcsa_result_id INTEGER AUTO_INCREMENT COMMENT'Unique identifier for each rcsa_result table',
risk_control_matrix_id INTEGER COMMENT 'risk_control_matrix_id is reference id of risk_control_matrix table ',
type VARCHAR(50)  COMMENT'type of rcsa_result table',
reference_id INTEGER COMMENT'reference_id of rcsa_result table',
parent_reference_id INTEGER COMMENT'parent_reference_id of rcsa_result table',
residual_risk DECIMAL(10,4)  COMMENT'residual_risk of rcsa_result table',
residual_risk_interpretation VARCHAR(100) COMMENT'residual_risk_interpretation of rcsa_result table',
parent_refrence_type VARCHAR(100) COMMENT'parent_refrence_type of rcsa_result table',
is_active bit(1) COMMENT 'is rcsa_result active or not',
created_by VARCHAR(50) COMMENT 'record created name' ,
created_time TIMESTAMP null COMMENT 'record created time',
last_modified_by VARCHAR(50) COMMENT 'last record modified name',
last_modified_date TIMESTAMP null COMMENT 'last record modified time',
PRIMARY KEY(rcsa_result_id)
);


DROP TABLE IF EXISTS rcsa_result_audit;
CREATE TABLE rcsa_result_audit(
rcsa_result_id INTEGER AUTO_INCREMENT,
risk_control_matrix_id INTEGER NOT NULL,
type VARCHAR(50),
reference_id INTEGER ,
parent_reference_id INTEGER ,
residual_risk DECIMAL(10,4) ,
residual_risk_interpretation VARCHAR(100),
parent_refrence_type VARCHAR(100),
is_active bit(1) COMMENT 'is rcsa_result active or not',
created_by VARCHAR(50) COMMENT 'record created name' ,
created_time TIMESTAMP null COMMENT 'record created time',
last_modified_by VARCHAR(50) COMMENT 'last record modified name',
last_modified_date TIMESTAMP null COMMENT 'last record modified time',
revision_id int NOT NULL,
revision_type tinyint DEFAULT NULL,
PRIMARY KEY(rcsa_result_id,revision_id),
FOREIGN KEY (revision_id) REFERENCES revision_info(rev_id)
);



DROP TABLE IF EXISTS compliance_risk_control_matrix;
CREATE TABLE compliance_risk_control_matrix (
compliance_risk_control_matrix_id  INTEGER AUTO_INCREMENT  COMMENT'Unique identifier for each compliance_risk_control_matrix table',
organisation_id INTEGER  COMMENT'organisation_id is reference id of organisation table',
department_id INTEGER COMMENT'department_id is reference id of organisation table',
product_id INTEGER COMMENT'product_id is reference id of organisation table',
theme_id INTEGER COMMENT'theme_id is reference id of theme table',
group_circular_id INTEGER COMMENT'group_circular_id is reference id of group_circular table',
circular_id INTEGER COMMENT'circular_id is reference id of circular table',
timeline TIMESTAMP COMMENT'timeline of compliance_risk_control_matrix table',
status VARCHAR(20) COMMENT'status of compliance_risk_control_matrix table',
assessment_initiation TIMESTAMP COMMENT'assessment_initiation of compliance_risk_control_matrix table',
assessment_performed_on TIMESTAMP COMMENT'assessment_performed_on of compliance_risk_control_matrix table',
attachment_path VARCHAR(200) COMMENT'attachment_path of compliance_risk_control_matrix table',
notes VARCHAR(500) COMMENT'notes of compliance_risk_control_matrix table',
cra_serial_no  VARCHAR(200) COMMENT'cra_serial_no of compliance_risk_control_matrix table',
organisation_residual_risk VARCHAR(200) COMMENT'organisation_residual_risk of compliance_risk_control_matrix table',
organisation_residual_risk_interpretation VARCHAR(200) COMMENT'organisation_residual_risk_interpretation of compliance_risk_control_matrix table',
is_active bit(1) COMMENT 'is compliance risk_control_matrix active or not',
created_by VARCHAR(50) COMMENT 'record created name' ,
created_time TIMESTAMP null COMMENT 'record created time',
last_modified_by VARCHAR(50) COMMENT 'last record modified name',
last_modified_date TIMESTAMP null COMMENT 'last record modified time',
assessment_start_year TIMESTAMP null COMMENT 'assessment performed start date of compliance_risk_control_matrix table',
assessment_end_year TIMESTAMP null COMMENT 'assessment performed end date of compliance_risk_control_matrix table',
rejection_notes TEXT COMMENT 'assessment rejection notes of compliance_risk_control_matrix table',
approver_notes TEXT COMMENT 'assessment approve notes of compliance_risk_control_matrix table',
PRIMARY KEY(compliance_risk_control_matrix_id)
);

DROP TABLE IF EXISTS compliance_risk_control_matrix_risk;
CREATE TABLE compliance_risk_control_matrix_risk (
compliance_risk_control_matrix_risk_id INTEGER  AUTO_INCREMENT COMMENT'Unique identifier for each compliance_risk_control_matrix_risk table',
risk_id INTEGER COMMENT 'risk_id is reference id of risk table',
circular_id INTEGER COMMENT'circular_id is reference id of circular table',
on_business_continuity INTEGER COMMENT'on_business_continuity of compliance_risk_control_matrix_risk table',
penalties INTEGER COMMENT'penalties of compliance_risk_control_matrix_risk table',
legal_action INTEGER COMMENT'legal_action of compliance_risk_control_matrix_risk table',
reputation INTEGER COMMENT'reputation of compliance_risk_control_matrix_risk table',
change_in_regulation  INTEGER COMMENT'change_in_regulation of compliance_risk_control_matrix_risk table',
change_in_business INTEGER COMMENT'change_in_business of compliance_risk_control_matrix_risk table',
change_in_process INTEGER COMMENT'change_in_process of compliance_risk_control_matrix_risk table',
external_panel_action_by_regulation INTEGER COMMENT'external_panel_action_by_regulation of compliance_risk_control_matrix_risk table',
level_of_training_and_awareness  INTEGER COMMENT'level_of_training_and_awareness of compliance_risk_control_matrix_risk table',
frequency VARCHAR(255) COMMENT'frequency of compliance_risk_control_matrix_risk table',
residual_risk DECIMAL(10, 2) COMMENT'residual_risk of compliance_risk_control_matrix_risk table',
residual_risk_interpretation VARCHAR(255) COMMENT'residual_risk_interpretation of compliance_risk_control_matrix_risk table',
notes TEXT COMMENT'notes of compliance_risk_control_matrix_risk table',
compliance_risk_control_matrix_id INTEGER COMMENT'compliance_risk_control_matrix_id  reference id of compliance_risk_control_matrix table',
PRIMARY KEY(compliance_risk_control_matrix_risk_id)
);



DROP TABLE IF EXISTS compliance_risk_control_matrix_control;
CREATE TABLE compliance_risk_control_matrix_control (
compliance_risk_control_matrix_control_id INTEGER AUTO_INCREMENT  COMMENT'unique identifier for each compliance_risk_control_matrix_control table',
control_id INTEGER COMMENT 'control_id is reference id of control table',
level_of_detection VARCHAR(200) COMMENT'level_of_detection of risk_control_matrix_control table',
level_of_review VARCHAR(200) COMMENT'level_of_review of risk_control_matrix_control table',
level_of_automation VARCHAR(200) COMMENT'level_of_automation of risk_control_matrix_control table',
control_frequency VARCHAR(200) COMMENT'control_frequency of risk_control_matrix_control table',
performance_of_control INTEGER COMMENT'performance_of_control of risk_control_matrix_control table',
risk_control_matrix_risk_id INTEGER COMMENT'risk_control_matrix_risk_id is reference id of risk_control_matrix_risk table',
compliance_risk_control_matrix_risk_id INTEGER COMMENT'compliance_risk_control_matrix_risk_id is reference id of compliance_risk_control_matrix_risk table',
PRIMARY KEY(compliance_risk_control_matrix_control_id)
);


DROP TABLE IF EXISTS cra_result;
CREATE TABLE cra_result(
cra_result_id INTEGER AUTO_INCREMENT   COMMENT'unique identifier for each cra_result table',
compliance_risk_control_matrix_id INTEGER NOT NULL COMMENT 'compliance_risk_control_matrix_id is reference id of compliance_risk_control_matrix table',
type VARCHAR(50)  COMMENT'type of cra_result table',
reference_id INTEGER  COMMENT'reference_id of cra_result table',
parent_reference_id INTEGER  COMMENT'parent_reference_id of cra_result table',
residual_risk DECIMAL(10,4)  COMMENT'residual_risk of cra_result table',
residual_risk_interpretation VARCHAR(100)  COMMENT'residual_risk_interpretation of cra_result table',
parent_refrence_type VARCHAR(100)  COMMENT'parent_refrence_type of cra_result table',
is_active bit(1) COMMENT 'is rcsa_result active or not',
created_by VARCHAR(50) COMMENT 'record created name' ,
created_time TIMESTAMP null COMMENT 'record created time',
last_modified_by VARCHAR(50) COMMENT 'last record modified name',
last_modified_date TIMESTAMP null COMMENT 'last record modified time',
PRIMARY KEY(cra_result_id)
);




DROP TABLE IF EXISTS self_certification_matrix;
CREATE TABLE self_certification_matrix(
self_certification_matrix_id INTEGER AUTO_INCREMENT COMMENT'unique identifier for each self_certification_matrix table',
organisation_id INTEGER COMMENT 'organisation id is reference id of organisation table ' ,
department_id INTEGER COMMENT'department_id is reference id of organisation table',
product_id INTEGER COMMENT'product_id is reference id of organisation table',
theme_id INTEGER COMMENT'theme_id is reference id of theme table',
group_circular_id INTEGER COMMENT'group_circular_id is reference id of group_circular table',
circular_id INTEGER COMMENT'circular_id is reference id of circular table',
    status VARCHAR(50)  COMMENT'status  of self_certification_matrix table',
    notes text  COMMENT'notes  of self_certification_matrix table',
    sc_serial_no VARCHAR(50)  COMMENT'sc_serial_no  of self_certification_matrix table',
    assessment_start_year TIMESTAMP null COMMENT 'assessment performed start date',
    assessment_end_year TIMESTAMP null COMMENT 'assessment performed end date',
    rejection_notes TEXT COMMENT 'assessment rejection notes',
    approver_notes TEXT COMMENT 'assessment approve notes',
    assessment_initiation TIMESTAMP  COMMENT'assessment_initiation  of self_certification_matrix table',
    assessment_performed_on TIMESTAMP  COMMENT'assessment_performed_on  of self_certification_matrix table',
    is_active bit(1) COMMENT 'is sca active or not',
    created_by VARCHAR(50) COMMENT 'record created name' ,
    created_time TIMESTAMP null COMMENT 'record created time',
    last_modified_by VARCHAR(50) COMMENT 'last record modified name',
    last_modified_date TIMESTAMP null COMMENT 'last record modified time',
    PRIMARY KEY(self_certification_matrix_id)
);


DROP TABLE IF EXISTS self_certification_matrix_audit;
CREATE TABLE self_certification_matrix_audit(
    self_certification_matrix_id INTEGER AUTO_INCREMENT COMMENT 'self certification matrix id',
    organisation_id INTEGER ,
    department_id INTEGER ,
    theme_id INTEGER,
    group_circular_id INTEGER ,
    circular_id INTEGER ,
    status VARCHAR(50) ,
    notes text,
    sc_serial_no VARCHAR(50) ,
    assessment_start_year TIMESTAMP null COMMENT 'assessment performed start date',
    assessment_end_year TIMESTAMP null COMMENT 'assessment performed end date',
    rejection_notes TEXT COMMENT 'assessment rejection notes',
    approver_notes TEXT COMMENT 'assessment approve notes',
    assessment_initiation TIMESTAMP,
    assessment_performed_on TIMESTAMP,
    is_active bit(1) COMMENT 'is rcsa_result active or not',
    created_by VARCHAR(50) COMMENT 'record created name' ,
    created_time TIMESTAMP null COMMENT 'record created time',
    last_modified_by VARCHAR(50) COMMENT 'last record modified name',
    last_modified_date TIMESTAMP null COMMENT 'last record modified time',
    revision_id int NOT NULL,
    revision_type tinyint DEFAULT NULL,
    PRIMARY KEY(self_certification_matrix_id,revision_id),
    FOREIGN KEY (revision_id) REFERENCES revision_info(rev_id)
);



DROP TABLE IF EXISTS self_certification_matrix_risk;
CREATE TABLE self_certification_matrix_risk(
    self_certification_matrix_risk_id INTEGER AUTO_INCREMENT COMMENT 'unique identification fo each self certification matrix risk',
risk_id INTEGER COMMENT 'risk_id is reference id of risk table',
circular_id INTEGER COMMENT'circular_id is reference id of circular table',
    self_certification_matrix_id INTEGER COMMENT'self_certification_matrix_id is reference id of self_certification_matrix table',
    breach_id INTEGER COMMENT'breach_id is reference id of breach_ table',
    self_certification_rating VARCHAR(150) COMMENT'self_certification_rating  of self_certification_matrix_risk table',
    is_active bit(1) COMMENT 'is self_certification_matrix_risk active or not',
    created_by VARCHAR(50) COMMENT 'record created name' ,
    created_time TIMESTAMP null COMMENT 'record created time',
    last_modified_by VARCHAR(50) COMMENT 'last record modified name',
    last_modified_date TIMESTAMP null COMMENT 'last record modified time',
    PRIMARY KEY(self_certification_matrix_risk_id)
);


DROP TABLE IF EXISTS self_certification_matrix_risk_audit;
CREATE TABLE self_certification_matrix_risk_audit(
    self_certification_matrix_risk_id INTEGER AUTO_INCREMENT COMMENT 'unique identification fo each self certification matrix risk',
risk_id INTEGER COMMENT 'risk_id is reference id of risk table',
circular_id INTEGER COMMENT'circular_id is reference id of circular table',
    self_certification_matrix_id INTEGER COMMENT'self_certification_matrix_id is reference id of self_certification_matrix table',
    breach_id INTEGER COMMENT'breach_id is reference id of breach_ table',
    self_certification_rating VARCHAR(150) COMMENT'self_certification_rating  of self_certification_matrix_risk table',
    is_active bit(1) COMMENT 'is self_certification_matrix_risk active or not',
created_by VARCHAR(50) COMMENT 'record created name' ,
created_time TIMESTAMP null COMMENT 'record created time',
last_modified_by VARCHAR(50) COMMENT 'last record modified name',
last_modified_date TIMESTAMP null COMMENT 'last record modified time',
revision_id int NOT NULL,
revision_type tinyint DEFAULT NULL,
PRIMARY KEY(self_certification_matrix_risk_id,revision_id),
FOREIGN KEY (revision_id) REFERENCES revision_info(rev_id)
);


DROP TABLE IF EXISTS kri_interpretation;
CREATE TABLE kri_interpretation(
kri_interpretation_id INTEGER AUTO_INCREMENT COMMENT 'unique identification for each kri interpretation',
threshold_min INTEGER COMMENT'threshold_min of kri_interpretation table',
threshold_max INTEGER COMMENT'threshold_max of kri_interpretation table',
operator VARCHAR(150) COMMENT'operator of kri_interpretation table',
min_operator VARCHAR(150) COMMENT'min_operator of kri_interpretation table',
max_operator VARCHAR(150) COMMENT'max_operator of kri_interpretation table',
interpretation VARCHAR(150) COMMENT'interpretation of kri_interpretation table',
legend VARCHAR(150) COMMENT'legend of kri_interpretation table',
trend VARCHAR(150) COMMENT'trend of kri_interpretation table',
kri_value_indication VARCHAR(150) COMMENT'kri_value_indication of kri_interpretation table',
PRIMARY KEY(kri_interpretation_id)
);


INSERT INTO kri_interpretation (threshold_min, threshold_max,operator,min_operator,max_operator, interpretation,legend, trend,kri_value_indication)
VALUES
(null, 7,'LTE',null, 'LTE','Low','Green','Positive movement','Favorable Increase'),
(7,10,'LTE','GT', 'LTE', 'Medium','Amber', 'Negative movement','Favorable Decrease'),
(10,null,null,'GT',null,'High','Red', 'Negative movement','Adverse increase'),
(null,null,null,null, null,null,null, 'Positive movement','Adverse decrease');



DROP TABLE IF EXISTS kri;
CREATE TABLE kri (
kri_id INTEGER AUTO_INCREMENT COMMENT 'unique identification for each kri ',
description VARCHAR(255) COMMENT'description of kri table',
owner VARCHAR(255) COMMENT'owner of kri table',
organisation_id INTEGER COMMENT 'organisation id is reference id of organisation table ' ,
department_id INTEGER COMMENT'department_id is reference id of organisation table',
type VARCHAR(255) COMMENT'type of kri table',
risk_category VARCHAR(255) COMMENT'risk_category of kri table',
risk_id INTEGER COMMENT'risk id reference of risk table',
circular_id INTEGER COMMENT'circular id reference of circular table',
regulation_id INTEGER COMMENT'regulation_id  reference of regulation table',
process_id INTEGER COMMENT'process_id reference of process table',
sub_process_id INTEGER COMMENT'sub_process_id reference of sub_process table',
unit VARCHAR(255) COMMENT'unit of kri table',
value INTEGER COMMENT'value of kri table',
currency VARCHAR(255) COMMENT'currency of kri table',
frequency VARCHAR(255) COMMENT'frequency of kri table',
min_Value INTEGER COMMENT'min_Value of kri table',
max_value INTEGER COMMENT'max_value of kri table',
inner_threshold INTEGER COMMENT'inner_threshold of kri table',
outer_threshold INTEGER COMMENT'outer_threshold of kri table',
kri_value INTEGER COMMENT'kri_value of kri table',
kri_value_indicator VARCHAR(255) COMMENT'kri_value_indicator of kri table',
execution_process VARCHAR(255) COMMENT'execution_process of kri table',
interpretation VARCHAR(255) COMMENT'interpretation of kri table',
legend VARCHAR(255) COMMENT'legend of kri table',
trend VARCHAR(255) COMMENT'trend of kri table',
comment VARCHAR(400) COMMENT'comment of kri table',
accepter_reject_comment VARCHAR(400) COMMENT'accepter_reject_comment of kri table',
approver_reject_comment VARCHAR(400) COMMENT'approver_reject_comment of kri table',
kri_serial_number VARCHAR(255) COMMENT'kri_serial_number of kri table',
status VARCHAR(255) COMMENT'status of kri table',
is_active bit(1) COMMENT 'is kri active or not',
created_by VARCHAR(50) COMMENT 'record created name' ,
created_time TIMESTAMP null COMMENT 'record created time',
last_modified_by VARCHAR(50) COMMENT 'last record modified name',
last_modified_date TIMESTAMP null COMMENT 'last record modified time',
PRIMARY KEY(kri_id)
);

INSERT INTO configurable_master (configurable_id, configurable_key, configurable_value, parent_configurable_id, created_time, created_by, last_modified_date, last_modified_by) VALUES
(1, 'Level-I Basel Business Line', 'Retail', 0, NULL, NULL, NULL, NULL),
(2, 'Level-II Basel Business Line', 'Liabilities', 1, NULL, NULL, NULL, NULL),
(3, 'Level-II Basel Business Line', 'Loans', 1, NULL, NULL, NULL, NULL),
(4, 'Level-I Event Category', 'Event Category 1', 0, NULL, NULL, NULL, NULL),
(5, 'Level-II Event Category', 'Event Category2', 4, NULL, NULL, NULL, NULL),
(6, 'Level-I Risk Category', 'Risk Category1', 0, NULL, NULL, NULL, NULL),
(7, 'Level-II Risk Category', 'Risk Category2', 6, NULL, NULL, NULL, NULL),
(8, 'internal_business_line', 'internal_business_line1', 0, NULL, NULL, NULL, NULL);


DROP TABLE IF EXISTS scenario;
CREATE TABLE scenario(
scenario_id INTEGER AUTO_INCREMENT  COMMENT 'unique identification of scenario id',
organisation_id INTEGER COMMENT 'organisation id is reference id of organisation table ' ,
scenario_description VARCHAR(150)  COMMENT 'scenario_description of scenario table',
causes_level_1 VARCHAR(150) COMMENT 'causes_level_1 of scenario table' ,
causes_level_2 VARCHAR(150) COMMENT 'causes_level_2 of scenario table',
effect VARCHAR(150) COMMENT 'effect of scenario table',
control VARCHAR(150) COMMENT 'control of scenario table',
mitigity_action VARCHAR(150) COMMENT 'mitigity_action of scenario table',
risk_event_type_level_1 VARCHAR(150) COMMENT 'risk_event_type_level_1 of scenario table',
risk_event_type_level_2 VARCHAR(150) COMMENT 'risk_event_type_level_2 of scenario table',
risk_event_type_level_3 VARCHAR(150) COMMENT 'risk_event_type_level_3 of scenario table',
business_line_level_1 VARCHAR(150) COMMENT 'business_line_level_1 of scenario table',
business_line_level_2 VARCHAR(150) COMMENT 'business_line_level_2 of scenario table',
notes VARCHAR(200) COMMENT 'notes of scenario table',
diversification_over_all_risk DECIMAL(10,2) COMMENT 'diversification_over_all_risk of scenario table',
corporate_finance DECIMAL(10,2) COMMENT 'corporate_finance of scenario table',
trading_and_sales DECIMAL(10,2) COMMENT 'trading_and_sales of scenario table',
retail_banking DECIMAL(10,2) COMMENT 'retail_banking of scenario table',
commercial_banking DECIMAL(10,2) COMMENT 'commercial_banking of scenario table',
payment_and_settlement DECIMAL(10,2) COMMENT 'payment_and_settlement of scenario table',
agency_services DECIMAL(10,2) COMMENT 'agency_services of scenario table',
asset_management DECIMAL(10,2) COMMENT 'asset_management of scenario table',
retail_brokerage DECIMAL(10,2) COMMENT 'retail_brokerage of scenario table',
chance_of_occurance INTEGER COMMENT 'chance_of_occurance of scenario table',
time_duration INTEGER COMMENT 'time_duration of scenario table',
qualitatively INTEGER COMMENT 'qualitatively of scenario table',
financial_business_loss INTEGER COMMENT 'financial_business_loss of scenario table',
operational_distruption INTEGER COMMENT 'operational_distruption of scenario table',
regulatory_penalty INTEGER COMMENT 'regulatory_penalty of scenario table',
reputational_brand_impact INTEGER COMMENT 'reputational_brand_impact of scenario table',
scenario_serial_no VARCHAR(150) COMMENT 'scenario_serial_no of scenario table',
status VARCHAR(50) COMMENT 'status of scenario table',
non_statistical_analysis_predicted_loss VARCHAR(50) COMMENT 'non_statistical_analysis_predicted_loss of scenario table',
creator_notes VARCHAR(400) COMMENT 'creator_notes of scenario table',
assesser_notes VARCHAR(400) COMMENT 'assesser_notes of scenario table',
approver_notes VARCHAR(400) COMMENT 'approver_notes of scenario table',
rejector_notes VARCHAR(400) COMMENT 'rejector_notes of scenario table',
is_active bit(1) COMMENT 'is scenario active or not',
created_by VARCHAR(50) COMMENT 'record created name' ,
created_time TIMESTAMP null COMMENT 'record created time',
last_modified_by VARCHAR(50) COMMENT 'last record modified name',
last_modified_date TIMESTAMP null COMMENT 'last record modified time',
PRIMARY KEY(scenario_id)
);

DROP TABLE IF EXISTS scenario_audit;
CREATE TABLE scenario_audit(
scenario_id INTEGER AUTO_INCREMENT COMMENT 'unique identification of scenario id',
organisation_id INTEGER ,
scenario_description VARCHAR(150) ,
causes_level_1 VARCHAR(150) ,
causes_level_2 VARCHAR(150) ,
effect VARCHAR(150) ,
control VARCHAR(150) ,
mitigity_action VARCHAR(150) ,
risk_event_type_level_1 VARCHAR(150),
risk_event_type_level_2 VARCHAR(150),
risk_event_type_level_3 VARCHAR(150) ,
business_line_level_1 VARCHAR(150) ,
business_line_level_2 VARCHAR(150) ,
diversification_over_all_risk DECIMAL(10,2),
corporate_finance DECIMAL(10,2),
trading_and_sales DECIMAL(10,2),
retail_banking DECIMAL(10,2),
commercial_banking DECIMAL(10,2),
payment_and_settlement DECIMAL(10,2),
agency_services DECIMAL(10,2),
asset_management DECIMAL(10,2),
retail_brokerage DECIMAL(10,2),
chance_of_occurance INTEGER,
time_duration INTEGER,
qualitatively INTEGER,
financial_business_loss INTEGER,
operational_distruption INTEGER,
regulatory_penalty INTEGER,
reputational_brand_impact INTEGER,
scenario_serial_no VARCHAR(150) ,
status VARCHAR(50),
is_active bit(1) COMMENT 'is scenario active or not',
creator_notes VARCHAR(400),
assesser_notes VARCHAR(400),
approver_notes VARCHAR(400),
rejector_notes VARCHAR(400),
created_by VARCHAR(50) COMMENT 'record created name' ,
created_time TIMESTAMP null COMMENT 'record created time',
last_modified_by VARCHAR(50) COMMENT 'last record modified name',
last_modified_date TIMESTAMP null COMMENT 'last record modified time',
revision_id int NOT NULL,
revision_type tinyint DEFAULT NULL,
PRIMARY KEY(scenario_id,revision_id),
FOREIGN KEY (revision_id) REFERENCES revision_info(rev_id)
);


DROP TABLE IF EXISTS scenario_historic_data;
CREATE TABLE scenario_historic_data(
scenario_historic_data_id INTEGER AUTO_INCREMENT COMMENT 'internal_external_historic_data id',
scenario_id INTEGER COMMENT 'scenario_id is reference id of scenario table',
independent_variable_x DECIMAL(10,2) COMMENT 'independent_variable_x  of scenario table',
dependent_variable_y DECIMAL(10,2) COMMENT 'dependent_variable_y of scenario table',
unit VARCHAR(150) COMMENT 'unit of scenario table',
type VARCHAR(150) COMMENT 'type of scenario table',
is_active bit(1) COMMENT 'is scenario active or not',
created_by VARCHAR(50) COMMENT 'record created name' ,
created_time TIMESTAMP null COMMENT 'record created time',
last_modified_by VARCHAR(50) COMMENT 'last record modified name',
last_modified_date TIMESTAMP null COMMENT 'last record modified time',
PRIMARY KEY(scenario_historic_data_id)
);

DROP TABLE IF EXISTS scenario_historic_data_audit;
CREATE TABLE scenario_historic_data_audit(
scenario_historic_data_id INTEGER AUTO_INCREMENT COMMENT 'internal_external_historic_data id',
scenario_id INTEGER,
independent_variable_x DECIMAL(10,2),
dependent_variable_y DECIMAL(10,2),
unit VARCHAR(150) ,
type VARCHAR(150),
is_active bit(1) COMMENT 'is scenario active or not',
created_by VARCHAR(50) COMMENT 'record created name' ,
created_time TIMESTAMP null COMMENT 'record created time',
last_modified_by VARCHAR(50) COMMENT 'last record modified name',
last_modified_date TIMESTAMP null COMMENT 'last record modified time',
revision_id int NOT NULL,
revision_type tinyint DEFAULT NULL,
PRIMARY KEY(scenario_historic_data_id,revision_id),
FOREIGN KEY (revision_id) REFERENCES revision_info(rev_id)
);


INSERT INTO configurable_master (configurable_id, configurable_key, configurable_value, parent_configurable_id, organisation_id, is_active, created_time, created_by, last_modified_date, last_modified_by) VALUES
(1, 'Level-I Basel Business Line', 'Corporate Finance', 0, NULL, 1, NULL, NULL, NULL, NULL),
(2, 'Level-II Basel Business Line', 'Government Finance', 1, NULL, 1, NULL, NULL, NULL, NULL),
(3, 'Level-II Basel Business Line', 'Merchant Banking', 1, NULL, 1, NULL, NULL, NULL, NULL),
(4, 'Level-II Basel Business Line', 'Advisory Services', 1, NULL, 1, NULL, NULL, NULL, NULL),
(5, 'Level-I Basel Business Line', 'Trading & Proprietary Positions Sales', 0, NULL, 1, NULL, NULL, NULL, NULL),
(6, 'Level-II Basel Business Line', 'Sales', 5, NULL, 1, NULL, NULL, NULL, NULL),
(7, 'Level-II Basel Business Line', 'Market Making', 5, NULL, 1, NULL, NULL, NULL, NULL),
(8, 'Level-II Basel Business Line', 'Proprietary Positions', 5, NULL, 1, NULL, NULL, NULL, NULL),
(9, 'Level-II Basel Business Line', 'Treasury', 5, NULL, 1, NULL, NULL, NULL, NULL),
(10, 'Level-I Basel Business Line', 'Payment and Settlement', 0, NULL, 1, NULL, NULL, NULL, NULL),
(11, 'Level-II Basel Business Line', 'External Clients', 10, NULL, 1, NULL, NULL, NULL, NULL),
(12, 'Level-I Basel Business Line', 'Agency Services', 0, NULL, 1, NULL, NULL, NULL, NULL),
(13, 'Level-II Basel Business Line', 'Custody', 12, NULL, 1, NULL, NULL, NULL, NULL),
(14, 'Level-II Basel Business Line', 'Corporate Agency', 12, NULL, 1, NULL, NULL, NULL, NULL),
(15, 'Level-II Basel Business Line', 'Corporate Trust', 12, NULL, 1, NULL, NULL, NULL, NULL),
(16, 'Level-I Basel Business Line', 'Asset Management', 0, NULL, 1, NULL, NULL, NULL, NULL),
(17, 'Level-II Basel Business Line', 'Discretionary Fund Management', 16, NULL, 1, NULL, NULL, NULL, NULL),
(18, 'Level-II Basel Business Line', 'Non-Discretionary Fund Management', 16, NULL, 1, NULL, NULL, NULL, NULL),
(19, 'Level-I Basel Business Line', 'Retail Brokerage', 0, NULL, 1, NULL, NULL, NULL, NULL),
(20, 'Level-II Basel Business Line', 'Retail Brokerage#', 19, NULL, 1, NULL, NULL, NULL, NULL),
(21, 'Level-I Basel Business Line', 'Retail Banking', 0, NULL, 1, NULL, NULL, NULL, NULL),
(22, 'Level-II Basel Business Line', 'Private Banking', 21, NULL, 1, NULL, NULL, NULL, NULL),
(23, 'Level-II Basel Business Line', 'Card Services', 21, NULL, 1, NULL, NULL, NULL, NULL),
(24, 'Level-I Basel Business Line', 'Commercial Banking', 0, NULL, 1, NULL, NULL, NULL, NULL),
(25, 'Level-II Basel Business Line', 'Commercial Banking', 24, NULL, 1, NULL, NULL, NULL, NULL),
(26, 'Level-I Event Category', 'Internal fraud', 0, NULL, 1, NULL, NULL, NULL, NULL),
(27, 'Level-II Event Category', 'Unauthorised activity', 26, NULL, 1, NULL, NULL, NULL, NULL),
(28, 'Level-II Event Category', 'Theft and fraud', 26, NULL, 1, NULL, NULL, NULL, NULL),
(29, 'Level-I Event Category', 'External fraud', 0, NULL, 1, NULL, NULL, NULL, NULL),
(30, 'Level-II Event Category', 'Theft and fraud', 29, NULL, 1, NULL, NULL, NULL, NULL),
(31, 'Level-II Event Category', 'Systems security', 29, NULL, 1, NULL, NULL, NULL, NULL),
(32, 'Level-I Event Category', 'Employment practices and workplace safety', 0, NULL, 1, NULL, NULL, NULL, NULL),
(33, 'Level-II Event Category', 'Employee relations', 32, NULL, 1, NULL, NULL, NULL, NULL),
(34, 'Level-II Event Category', 'Safe environment', 32, NULL, 1, NULL, NULL, NULL, NULL),
(35, 'Level-II Event Category', 'Diversity and discrimination', 32, NULL, 1, NULL, NULL, NULL, NULL),
(36, 'Level-I Event Category', 'Clients, products and business practices', 0, NULL, 1, NULL, NULL, NULL, NULL),
(37, 'Level-II Event Category', 'Suitability, disclosure and fiduciary', 36, NULL, 1, NULL, NULL, NULL, NULL),
(38, 'Level-II Event Category', 'Improper business or market practices', 36, NULL, 1, NULL, NULL, NULL, NULL),
(39, 'Level-II Event Category', 'Product flaws', 36, NULL, 1, NULL, NULL, NULL, NULL),
(40, 'Level-II Event Category', 'Selection, sponsorship and exposure', 36, NULL, 1, NULL, NULL, NULL, NULL),
(41, 'Level-II Event Category', 'Advisory Activities', 36, NULL, 1, NULL, NULL, NULL, NULL),
(42, 'Level-I Event Category', 'Damage to physical assets', 0, NULL, 1, NULL, NULL, NULL, NULL),
(43, 'Level-II Event Category', 'Disasters and other events', 42, NULL, 1, NULL, NULL, NULL, NULL),
(44, 'Level-I Event Category', 'Business disruption and system failures', 0, NULL, 1, NULL, NULL, NULL, NULL),
(45, 'Level-II Event Category', 'Systems', 44, NULL, 1, NULL, NULL, NULL, NULL),
(46, 'Level-I Event Category', 'Execution, delivery and process management', 0, NULL, 1, NULL, NULL, NULL, NULL),
(47, 'Level-II Event Category', 'Transaction capture, execution and maintenance', 46, NULL, 1, NULL, NULL, NULL, NULL),
(48, 'Level-II Event Category', 'Monitoring and reporting', 46, NULL, 1, NULL, NULL, NULL, NULL),
(49, 'Level-II Event Category', 'Customer intake and documentation', 46, NULL, 1, NULL, NULL, NULL, NULL),
(50, 'Level-II Event Category', 'Customer/client account management', 46, NULL, 1, NULL, NULL, NULL, NULL),
(51, 'Level-II Event Category', 'Trade Counterparties', 46, NULL, 1, NULL, NULL, NULL, NULL),
(52, 'Level-II Event Category', 'Vendors and Suppliers', 46, NULL, 1, NULL, NULL, NULL, NULL),
(53, 'Level-3 Event Category', 'Natural disaster losses', 43, NULL, 1, NULL, NULL, NULL, NULL),
(54, 'Level-3 Event Category', 'Human losses from external sources (terrorism, vandalism)', 43, NULL, 1, NULL, NULL, NULL, NULL),
(55, 'Level-3 Event Category', 'Hardware', 45, NULL, 1, NULL, NULL, NULL, NULL),
(56, 'Level-3 Event Category', 'Software', 45, NULL, 1, NULL, NULL, NULL, NULL),
(57, 'Level-3 Event Category', 'Telecommunications', 45, NULL, 1, NULL, NULL, NULL, NULL),
(58, 'Level-3 Event Category', 'Utility outage/disruptions', 45, NULL, 1, NULL, NULL, NULL, NULL),
(59, 'Level-3 Event Category', 'Miscommunication', 47, NULL, 1, NULL, NULL, NULL, NULL),
(60, 'Level-3 Event Category', 'Data entry, maintenance or loading error', 47, NULL, 1, NULL, NULL, NULL, NULL),
(61, 'Level-3 Event Category', 'Missed deadline or responsibility', 47, NULL, 1, NULL, NULL, NULL, NULL),
(62, 'Level-3 Event Category', 'Model/system misoperation', 47, NULL, 1, NULL, NULL, NULL, NULL),
(63, 'Level-3 Event Category', 'Accounting error/entity attribution error', 47, NULL, 1, NULL, NULL, NULL, NULL),
(64, 'Level-3 Event Category', 'Other task mis-performance', 47, NULL, 1, NULL, NULL, NULL, NULL),
(65, 'Level-3 Event Category', 'Delivery failure', 47, NULL, 1, NULL, NULL, NULL, NULL),
(66, 'Level-3 Event Category', 'Collateral management failure', 47, NULL, 1, NULL, NULL, NULL, NULL),
(67, 'Level-3 Event Category', 'Reference Data Maintenance', 47, NULL, 1, NULL, NULL, NULL, NULL),
(68, 'Level-3 Event Category', 'Failed mandatory reporting obligation', 48, NULL, 1, NULL, NULL, NULL, NULL),
(69, 'Level-3 Event Category', 'Inaccurate external report (loss incurred)', 48, NULL, 1, NULL, NULL, NULL, NULL),
(70, 'Level-3 Event Category', 'Client permissions/disclaimers missing', 49, NULL, 1, NULL, NULL, NULL, NULL),
(71, 'Level-3 Event Category', 'Legal documents missing/incomplete', 49, NULL, 1, NULL, NULL, NULL, NULL),
(72, 'Level-3 Event Category', 'Unapproved access given to accounts', 50, NULL, 1, NULL, NULL, NULL, NULL),
(73, 'Level-3 Event Category', 'Incorrect client records (loss incurred)', 50, NULL, 1, NULL, NULL, NULL, NULL),
(74, 'Level-3 Event Category', 'Negligent loss or damage of client assets', 50, NULL, 1, NULL, NULL, NULL, NULL),
(75, 'Level-3 Event Category', 'Non-client counterparty misperformance', 51, NULL, 1, NULL, NULL, NULL, NULL),
(76, 'Level-3 Event Category', 'Misc. non-client counterparty disputes', 51, NULL, 1, NULL, NULL, NULL, NULL),
(77, 'Level-3 Event Category', 'Outsourcing', 51, NULL, 1, NULL, NULL, NULL, NULL),
(78, 'Level-3 Event Category', 'Vendor disputes', 51, NULL, 1, NULL, NULL, NULL, NULL),

('Cause Level 1', 'Employee error', 0, 1),
('Cause Level 1', 'System failure', 0, 1),
('Cause Level 1', 'Natural disaster', 0, 1),
('Cause Level 1', 'Internal fraud', 0, 1),
('Cause Level 1', 'External fraud', 0, 1),
('Cause Level 1', 'Business disruption', 0, 1),
('Cause Level 1', 'Physical damage to assets', 0, 1),
('Cause Level 1', 'Execution errors', 0, 1),
('Cause Level 1', 'Process management failures', 0, 1),
('Cause Level 1', 'Regulatory breaches', 0, 1),

('Cause Level 2', 'Inadequate training', 0, 1),
('Cause Level 2', 'Poor system maintenance', 0, 1),
('Cause Level 2', 'Lack of contingency planning', 0, 1),
('Cause Level 2', 'Weak internal controls', 0, 1),
('Cause Level 2', 'Insufficient security measures', 0, 1),
('Cause Level 2', 'Poor vendor management', 0, 1),
('Cause Level 2', 'Ineffective communication', 0, 1),
('Cause Level 2', 'Insufficient staffing', 0, 1),
('Cause Level 2', 'Outdated technology', 0, 1),
('Cause Level 2', 'Poorly designed processes', 0, 1);

DROP TABLE IF EXISTS incident;
CREATE TABLE incident (
    incident_id INTEGER AUTO_INCREMENT,
    organisation_id INTEGER,
    department_id INTEGER,
    branch_id INTEGER,
    category VARCHAR(255),
    sub_category VARCHAR(255),
    risk_id INTEGER,
    process_id INTEGER,
    sub_process_id INTEGER,
    level1_basel_business_line VARCHAR(255),
    level2_basel_business_line VARCHAR(255),
    level1_event_category VARCHAR(255),
    level2_event_category VARCHAR(255),
    description_of_the_incident TEXT,
    date_of_detection_of_the_incident TIMESTAMP,
    action_taken TEXT,
    long_term_action TEXT,
    date_of_reporting TIMESTAMP,
    root_cause_of_the_event TEXT,
    actual_loss DECIMAL(10,2),
    near_miss_event DECIMAL(10,2),
    estimated_loss_amount DECIMAL(10,2),
    net_actual_loss DECIMAL(10,2),
    net_actual_loss_with_insurance DECIMAL(10,2),
    insurance_other_recoveries VARCHAR(255),
    identifier VARCHAR(255),
    approver VARCHAR(255),
    contributing_factor_reason TEXT,
    creator_notes TEXT,
    validator_notes TEXT,
    approver_notes TEXT,
    status VARCHAR(50),
    incident_serial_no VARCHAR(255),
    is_active bit(1) COMMENT 'is scenario active or not',
    created_by VARCHAR(50) COMMENT 'record created name' ,
    created_time TIMESTAMP null COMMENT 'record created time',
    last_modified_by VARCHAR(50) COMMENT 'last record modified name',
    last_modified_date TIMESTAMP null COMMENT 'last record modified time',
    PRIMARY KEY(incident_id)
);


DROP TABLE IF EXISTS incident_audit;
CREATE TABLE incident_audit (
    incident_id INTEGER AUTO_INCREMENT,
    organisation_id INTEGER,
    department_id INTEGER,
    branch_id INTEGER,
    category VARCHAR(255),
    sub_category VARCHAR(255),
    risk_id INTEGER,
    process_id INTEGER,
    sub_process_id INTEGER,
    level1_basel_business_line VARCHAR(255),
    level2_basel_business_line VARCHAR(255),
    level1_event_category VARCHAR(255),
    level2_event_category VARCHAR(255),
    description_of_the_incident TEXT,
    date_of_detection_of_the_incident TIMESTAMP,
    action_taken TEXT,
    long_term_action TEXT,
    date_of_reporting TIMESTAMP,
    root_cause_of_the_event TEXT,
    actual_loss DECIMAL(10,2),
    near_miss_event DECIMAL(10,2),
    estimated_loss_amount DECIMAL(10,2),
    net_actual_loss DECIMAL(10,2),
    net_actual_loss_with_insurance DECIMAL(10,2),
    insurance_other_recoveries VARCHAR(255),
    identifier VARCHAR(255),
    approver VARCHAR(255),
    contributing_factor_reason TEXT,
    creator_notes TEXT,
    validator_notes TEXT,
    approver_notes TEXT,
    status VARCHAR(50),
    incident_serial_no VARCHAR(255),
    is_active bit(1) COMMENT 'is scenario active or not',
    created_by VARCHAR(50) COMMENT 'record created name' ,
    created_time TIMESTAMP null COMMENT 'record created time',
    last_modified_by VARCHAR(50) COMMENT 'last record modified name',
    last_modified_date TIMESTAMP null COMMENT 'last record modified time',
revision_id int NOT NULL,
revision_type tinyint DEFAULT NULL,
PRIMARY KEY(incident_id,revision_id),
FOREIGN KEY (revision_id) REFERENCES revision_info(rev_id)
);

INSERT INTO theme (theme_name, theme_description,is_active) VALUES
('Corporate Governance, Ethics & Committee based regulations', 'Covers Corporate Governance, Ethics & Committee based regulations',1),
('Prudential Regulations covering Statutory Ratios', 'Covers Prudential Regulations covering Statutory Ratios',1),
('KYC, Anti-Money Laundering, Regulatory Reporting for AML & Sanctions', 'Covers KYC, Anti-Money Laundering, Regulatory Reporting for AML & Sanctions',1),
('Fair Practices Code, Code of Conduct and Principles and Lending Regulations', 'Covers Fair Practices Code, Code of Conduct and Principles and Lending Regulations',1),
('Digital Personal Data Protection, Data Locatilization and Privacy', 'Covers Digital Personal Data Protection, Data Locatilization and Privacy',1),
('Customer Services, Customer Support and Reporting of Compliants', 'Covers Customer Services, Customer Support and Reporting of Compliants',1),
('Capital Aqequacy, Capital Computation, Weights and Net Owned Funds', 'Covers Capital Aqequacy, Capital Computation, Weights and Net Owned Funds',1),
('Outsourcing of Financial Services and review thereto', 'Covers Outsourcing of Financial Services and review thereto',1),
('Outsourcing of non-financial services and review thereto', 'Covers Outsourcing of non-financial services and review thereto',1),
('Other than AML & Sanctions Reporting both internal and external', 'Covers Other than AML & Sanctions Reporting both internal and external',1),
('Payments related regulatory matters such as aggregation, PPIs etc', 'Covers Payments related regulatory matters such as aggregation, PPIs etc',1),
('Cross border trade related matters including foregin exchange, payments, remittances', 'Covers Cross border trade related matters including foregin exchange, payments, remittances',1),
('Financial Crime other than AML, Sanctions covering Frauds, abuse, corruption etc', 'Covers Financial Crime other than AML, Sanctions covering Frauds, abuse, corruption etc',1),
('Other non-financial obligations applicable due to cross sectoral regulatory reasons', 'Covers Other non-financial obligations applicable due to cross sectoral regulatory reasons',1),
('Other non-financial obligations applicable not covered specifically in any defined category', 'Covers Other non-financial obligations applicable not covered specifically in any defined category');

ALTER TABLE token_generator add organisation_id Integer;

INSERT INTO notification_event_master (event_name, event_description, email_subject, email_template, is_email_required, is_active, created_time, created_by, last_modified_date, last_modified_by)
VALUES
('RESET PASSWORD', NULL, NULL, NULL, 1, 1, NULL, NULL, NULL, NULL),
('KRI REMINDER', NULL, 'kri reminder alert', NULL, 1, 1, NULL, NULL, NULL, NULL),
('KRI ESCALATION REMINDER', NULL, 'kri escalation reminder', NULL, 1, 1, NULL, NULL, NULL, NULL),
('RCSA PUBLISHED', NULL, NULL, NULL, 1, 1, NULL, NULL, NULL, NULL),
('RCSA ASSESSED', NULL, NULL, NULL, 1, 1, NULL, NULL, NULL, NULL),
('CRA PUBLISHED', NULL, 'CRA', NULL, 1, 1, NULL, NULL, NULL, NULL),
('CRA ASSESSED', NULL, 'CRA', NULL, 1, 1, NULL, NULL, NULL, NULL),
('SCA PUBLISHED', NULL, 'SCA', NULL, 1, 1, NULL, NULL, NULL, NULL),
('SCA ASSESSED', NULL, 'SCA', NULL, 1, 1, NULL, NULL, NULL, NULL),
('PROCESS CREATOR', NULL, 'PROCESS', NULL, 1, 1, NULL, NULL, NULL, NULL),
('PROCESS VALIDATOR', NULL, 'PROCESS', NULL, 1, 1, NULL, NULL, NULL, NULL),
('CIRCULAR CREATOR', NULL, 'CIRCULAR', NULL, 1, 1, NULL, NULL, NULL, NULL),
('CIRCULAR VALIDATOR', NULL, 'CIRCULAR', NULL, 1, 1, NULL, NULL, NULL, NULL),
('BREACH CREATOR', NULL, 'BREACH', NULL, 1, 1, NULL, NULL, NULL, NULL),
('BREACH ACCEPTOR', NULL, 'BREACH', NULL, 1, 1, NULL, NULL, NULL, NULL),
('BREACH APPROVER', NULL, 'BREACH', NULL, 1, 1, NULL, NULL, NULL, NULL),
('INCIDENT VALIDATOR', NULL, 'INCIDENT', NULL, 1, 1, NULL, NULL, NULL, NULL),
('INCIDENT APPROVER', NULL, 'INCIDENT', NULL, 1, 1, NULL, NULL, NULL, NULL);
('SCA_APPROVER',NULL, 'SCA',NULL, 1, 1,NULL,NULL,NULL,NULL);
('CRA_APPROVER',NULL, 'CRA',NULL, 1, 1,NULL,NULL,NULL,NULL);

