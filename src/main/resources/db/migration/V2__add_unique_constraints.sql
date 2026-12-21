
ALTER TABLE custumer
    ADD CONSTRAINT uk_custumer_cpf UNIQUE (cpf),
    ADD CONSTRAINT uk_custumer_email UNIQUE (email);

ALTER TABLE account
    ADD CONSTRAINT uk_account_number UNIQUE (account_number);