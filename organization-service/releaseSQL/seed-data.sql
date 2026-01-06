USE complisutra;

insert into revision_info_seq values (1);


insert into user_profile(user_name, first_name, is_active) values('superadmin', 'superadmin', true);
insert into user_profile(user_name, first_name, is_active) values('processcreator', 'processcreator', true);


-- password test123
insert into user(user_id, password) values (1, '$2a$10$tLSvJ1FLRLiauN4rvLSgiu0fO1YHikZ2bzcj3y8AH.ykibP25glwW');
-- insert into user(user_id, password) values (2, '$2a$10$tLSvJ1FLRLiauN4rvLSgiu0fO1YHikZ2bzcj3y8AH.ykibP25glwW');
insert into user(user_id, password) values (6, '$2a$10$tLSvJ1FLRLiauN4rvLSgiu0fO1YHikZ2bzcj3y8AH.ykibP25glwW');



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
-- INSERT INTO role_master (role_name, role_description, is_active, role_group)
-- SELECT * FROM (SELECT 'ISSUE_REMEDIATER' as role_name, '' as role_description, true, 'BREACH' as role_group)as
-- tmp WHERE NOT EXISTS (SELECT role_name FROM role_master WHERE role_name='BREACH_REMEDIATER') LIMIT 1;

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


insert into user_role_mapping(user_id, role_id, is_active) values (1,1, true);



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



insert into notification_setup(e_user_id, e_from_email, e_password, e_host, e_port, e_is_ssl, e_ssl_trust, e_key, is_active)values
('invest4edu@gmail.com', 'invest4edu@gmail.com', 'nttqwyylixtzpwpt', 'smtp.gmail.com', '587', false, "", 'Complisutras', true);



-- insert into notification_event_master(event_name, event_description, is_email_required, is_active) values ("RESET PASSWORD", "send password to user", true, true);
-- insert into notification_event_master(event_name, event_description, is_email_required, is_active) values ("KRI REMINDER", "send mail to kri user", true, true);
-- insert into notification_event_master(event_name, event_description, is_email_required, is_active) values ("KRI REMINDER", "send mail to kri user", true, true);



INSERT INTO residual_risk_rating (interpreting_residual_risk, score, score_operator,weights, weights_in_decimal,
aggregate_residual_risk_score_min, aggregate_residual_risk_score_max, aggregate_residual_risk_score_min_operator,
aggregate_residual_risk_score_max_operator,enterprise_risk_rating_interpretation,enterprise_risk_rating_min,enterprise_risk_rating_max)
VALUES
('Well Controlled', 1,'LTE' , 1, 0.01, null,5, null, 'LTE','Low',null,25),
('Meets expectation', 3.4, 'LTE' , 10, 0.1, 5,10, 'GT', 'LTE','Medium',25,50),
('Improvement needed (minor)',10,'LTE', 40, 0.4, 10,15, 'GT', 'LTE','High',50,100),
('Improvement needed (major)', 10,'GT', 80, 0.8,15,20, 'GT', 'LTE','Critical',100,120),
('No control',null,null, 100, 1, 20, null, 'GT', null,'Very Critical',120,null);



INSERT INTO kri_interpretation (threshold_min, threshold_max,operator,min_operator,max_operator, interpretation,legend, trend,kri_value_indication)
VALUES
(null, 7,'LTE',null, 'LTE','Low','Green','Positive movement','Favorable Increase'),
(7,10,'LTE','GT', 'LTE', 'Medium','Amber', 'Negative movement','Favorable Decrease'),
(10,null,null,'GT',null,'High','Red', 'Negative movement','Adverse increase'),
(null,null,null,null, null,null,null, 'Positive movement','Adverse decrease');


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

(79, 'Cause Level 1', 'Employee error', 0, null, 1,  NULL, NULL, NULL, NULL ),
(80,'Cause Level 1', 'System failure',  0, null, 1,  NULL, NULL, NULL, NULL),
(81, 'Cause Level 1', 'Natural disaster',  0, null, 1,  NULL, NULL, NULL, NULL),
(82, 'Cause Level 1', 'Internal fraud',  0, null, 1,  NULL, NULL, NULL, NULL),
(83, 'Cause Level 1', 'External fraud',  0, null, 1,  NULL, NULL, NULL, NULL),
(84, 'Cause Level 1', 'Business disruption',  0, null, 1,  NULL, NULL, NULL, NULL),
(85, 'Cause Level 1', 'Physical damage to assets',  0, null, 1,  NULL, NULL, NULL, NULL),
(86, 'Cause Level 1', 'Execution errors',  0, null, 1,  NULL, NULL, NULL, NULL),
(87, 'Cause Level 1', 'Process management failures',  0, null, 1,  NULL, NULL, NULL, NULL),
(88, 'Cause Level 1', 'Regulatory breaches',  0, null, 1,  NULL, NULL, NULL, NULL),

(89, 'Cause Level 2', 'Inadequate training',  79, null, 1,  NULL, NULL, NULL, NULL),
(90, 'Cause Level 2', 'Poor system maintenance',  79, null, 1,  NULL, NULL, NULL, NULL),
(91, 'Cause Level 2', 'Lack of contingency planning',  80, null, 1,  NULL, NULL, NULL, NULL),
(92, 'Cause Level 2', 'Weak internal controls',  80, null, 1,  NULL, NULL, NULL, NULL),
(93, 'Cause Level 2', 'Insufficient security measures',  81, null, 1,  NULL, NULL, NULL, NULL),
(94, 'Cause Level 2', 'Poor vendor management',  81, null, 1,  NULL, NULL, NULL, NULL),
(95, 'Cause Level 2', 'Ineffective communication',  82, null, 1,  NULL, NULL, NULL, NULL),
(96, 'Cause Level 2', 'Insufficient staffing',  82, null, 1,  NULL, NULL, NULL, NULL),
(97, 'Cause Level 2', 'Outdated technology',  83, null, 1,  NULL, NULL, NULL, NULL),
(98, 'Cause Level 2', 'Poorly designed processes',  84, null, 1,  NULL, NULL, NULL, NULL);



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
('Other non-financial obligations applicable not covered specifically in any defined category', 'Covers Other non-financial obligations applicable not covered specifically in any defined category', 1);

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
('INCIDENT APPROVER', NULL, 'INCIDENT', NULL, 1, 1, NULL, NULL, NULL, NULL),
('SCA_APPROVER',NULL, 'SCA',NULL, 1, 1,NULL,NULL,NULL,NULL),
('CRA_APPROVER',NULL, 'CRA',NULL, 1, 1,NULL,NULL,NULL,NULL);


insert into email_template_master(event_master_id, email_subject, email_template) values(1, "RESET PASSWORD", "Your Password is {#password#}");
insert into email_template_master(event_master_id, email_subject, email_template) values(2, "KRI REMINDER", "kri");
insert into email_template_master(event_master_id, email_subject, email_template) values(3, "RCSA PUBLISHED", "RCSA");
