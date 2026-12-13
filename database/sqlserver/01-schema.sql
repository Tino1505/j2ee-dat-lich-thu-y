-- Schema SQL Server V1–V3. Chỉ chạy trên database mới rỗng.

-- V1__initial_schema.sql
CREATE TABLE dbo.roles (
    id          BIGINT IDENTITY(1,1) NOT NULL,
    name        VARCHAR(30)          NOT NULL,
    description NVARCHAR(255)        NULL,
    CONSTRAINT PK_roles PRIMARY KEY (id),
    CONSTRAINT UQ_roles_name UNIQUE (name),
    CONSTRAINT CK_roles_name CHECK (name IN ('ROLE_ADMIN', 'ROLE_DOCTOR', 'ROLE_CUSTOMER'))
);
GO

CREATE TABLE dbo.users (
    id                BIGINT IDENTITY(1,1) NOT NULL,
    role_id           BIGINT               NOT NULL,
    email             VARCHAR(150)         NOT NULL,
    password_hash     VARCHAR(100)         NOT NULL,
    full_name         NVARCHAR(100)        NULL,
    phone             VARCHAR(15)          NULL,
    phone_verified    BIT                  NOT NULL CONSTRAINT DF_users_phone_verified DEFAULT (0),
    phone_verified_at DATETIME2(0)         NULL,
    avatar_url        VARCHAR(255)         NULL,
    enabled           BIT                  NOT NULL CONSTRAINT DF_users_enabled DEFAULT (1),
    last_login_at     DATETIME2(0)         NULL,
    created_at        DATETIME2(0)         NOT NULL CONSTRAINT DF_users_created_at DEFAULT (SYSDATETIME()),
    updated_at        DATETIME2(0)         NOT NULL CONSTRAINT DF_users_updated_at DEFAULT (SYSDATETIME()),
    CONSTRAINT PK_users PRIMARY KEY (id),
    CONSTRAINT UQ_users_email UNIQUE (email),
    CONSTRAINT FK_users_role FOREIGN KEY (role_id) REFERENCES dbo.roles (id)
);
GO

CREATE UNIQUE INDEX UX_users_phone
    ON dbo.users (phone)
    WHERE phone IS NOT NULL;
GO

CREATE UNIQUE INDEX UX_users_single_admin
    ON dbo.users (role_id)
    WHERE role_id = 1;
GO

CREATE TABLE dbo.phone_verification_codes (
    id            BIGINT IDENTITY(1,1) NOT NULL,
    user_id       BIGINT               NOT NULL,
    phone         VARCHAR(15)          NOT NULL,
    code_hash     VARCHAR(100)         NOT NULL,
    expires_at    DATETIME2(0)         NOT NULL,
    attempt_count INT                  NOT NULL CONSTRAINT DF_pvc_attempt_count DEFAULT (0),
    used_at       DATETIME2(0)         NULL,
    created_at    DATETIME2(0)         NOT NULL CONSTRAINT DF_pvc_created_at DEFAULT (SYSDATETIME()),
    CONSTRAINT PK_phone_verification_codes PRIMARY KEY (id),
    CONSTRAINT FK_pvc_user FOREIGN KEY (user_id) REFERENCES dbo.users (id),
    CONSTRAINT CK_pvc_attempt_count CHECK (attempt_count >= 0)
);
GO

CREATE INDEX IX_pvc_user_created
    ON dbo.phone_verification_codes (user_id, created_at DESC);
GO



CREATE TABLE dbo.customer_profiles (
    id            BIGINT IDENTITY(1,1) NOT NULL,
    user_id       BIGINT               NOT NULL,
    gender        VARCHAR(10)          NULL,
    date_of_birth DATE                 NULL,
    address       NVARCHAR(255)        NULL,
    created_at    DATETIME2(0)         NOT NULL CONSTRAINT DF_customer_profiles_created_at DEFAULT (SYSDATETIME()),
    updated_at    DATETIME2(0)         NOT NULL CONSTRAINT DF_customer_profiles_updated_at DEFAULT (SYSDATETIME()),
    CONSTRAINT PK_customer_profiles PRIMARY KEY (id),
    CONSTRAINT UQ_customer_profiles_user UNIQUE (user_id),
    CONSTRAINT FK_customer_profiles_user FOREIGN KEY (user_id) REFERENCES dbo.users (id),
    CONSTRAINT CK_customer_profiles_gender CHECK (gender IS NULL OR gender IN ('MALE', 'FEMALE', 'OTHER'))
);
GO

CREATE TABLE dbo.doctor_profiles (
    id                     BIGINT IDENTITY(1,1) NOT NULL,
    user_id                BIGINT               NOT NULL,
    specialization         NVARCHAR(100)        NOT NULL,
    license_number         VARCHAR(50)          NOT NULL,
    years_of_experience    INT                  NOT NULL CONSTRAINT DF_doctor_profiles_exp DEFAULT (0),
    bio                    NVARCHAR(1000)       NULL,
    accepting_appointments BIT                  NOT NULL CONSTRAINT DF_doctor_profiles_accepting DEFAULT (1),
    created_at             DATETIME2(0)         NOT NULL CONSTRAINT DF_doctor_profiles_created_at DEFAULT (SYSDATETIME()),
    updated_at             DATETIME2(0)         NOT NULL CONSTRAINT DF_doctor_profiles_updated_at DEFAULT (SYSDATETIME()),
    CONSTRAINT PK_doctor_profiles PRIMARY KEY (id),
    CONSTRAINT UQ_doctor_profiles_user UNIQUE (user_id),
    CONSTRAINT UQ_doctor_profiles_license UNIQUE (license_number),
    CONSTRAINT FK_doctor_profiles_user FOREIGN KEY (user_id) REFERENCES dbo.users (id),
    CONSTRAINT CK_doctor_profiles_exp CHECK (years_of_experience >= 0)
);
GO



CREATE TABLE dbo.pets (
    id         BIGINT IDENTITY(1,1) NOT NULL,
    owner_id   BIGINT               NOT NULL,
    name       NVARCHAR(50)         NOT NULL,
    species    VARCHAR(20)          NOT NULL,
    breed      NVARCHAR(100)        NULL,
    gender     VARCHAR(10)          NOT NULL,
    birth_date DATE                 NULL,
    weight_kg  DECIMAL(5,2)         NULL,
    color      NVARCHAR(50)         NULL,
    neutered   BIT                  NOT NULL CONSTRAINT DF_pets_neutered DEFAULT (0),
    notes      NVARCHAR(500)        NULL,
    image_url  VARCHAR(255)         NULL,
    deleted    BIT                  NOT NULL CONSTRAINT DF_pets_deleted DEFAULT (0),
    created_at DATETIME2(0)         NOT NULL CONSTRAINT DF_pets_created_at DEFAULT (SYSDATETIME()),
    updated_at DATETIME2(0)         NOT NULL CONSTRAINT DF_pets_updated_at DEFAULT (SYSDATETIME()),
    CONSTRAINT PK_pets PRIMARY KEY (id),
    CONSTRAINT FK_pets_owner FOREIGN KEY (owner_id) REFERENCES dbo.users (id),
    CONSTRAINT CK_pets_species CHECK (species IN ('DOG', 'CAT', 'BIRD', 'RABBIT', 'HAMSTER', 'OTHER')),
    CONSTRAINT CK_pets_gender CHECK (gender IN ('MALE', 'FEMALE', 'UNKNOWN')),
    CONSTRAINT CK_pets_weight CHECK (weight_kg IS NULL OR weight_kg > 0)
);
GO

CREATE INDEX IX_pets_owner_deleted
    ON dbo.pets (owner_id, deleted);
GO



CREATE TABLE dbo.doctor_schedules (
    id          BIGINT IDENTITY(1,1) NOT NULL,
    doctor_id   BIGINT               NOT NULL,
    day_of_week TINYINT              NOT NULL,
    start_time  TIME(0)              NOT NULL,
    end_time    TIME(0)              NOT NULL,
    active      BIT                  NOT NULL CONSTRAINT DF_doctor_schedules_active DEFAULT (1),
    CONSTRAINT PK_doctor_schedules PRIMARY KEY (id),
    CONSTRAINT UQ_doctor_schedules_slot UNIQUE (doctor_id, day_of_week, start_time),
    CONSTRAINT FK_doctor_schedules_doctor FOREIGN KEY (doctor_id) REFERENCES dbo.doctor_profiles (id),
    CONSTRAINT CK_doctor_schedules_dow CHECK (day_of_week BETWEEN 1 AND 7),
    CONSTRAINT CK_doctor_schedules_time CHECK (end_time > start_time)
);
GO

CREATE TABLE dbo.doctor_time_offs (
    id         BIGINT IDENTITY(1,1) NOT NULL,
    doctor_id  BIGINT               NOT NULL,
    start_at   DATETIME2(0)         NOT NULL,
    end_at     DATETIME2(0)         NOT NULL,
    reason     NVARCHAR(255)        NULL,
    created_by BIGINT               NOT NULL,
    created_at DATETIME2(0)         NOT NULL CONSTRAINT DF_doctor_time_offs_created_at DEFAULT (SYSDATETIME()),
    CONSTRAINT PK_doctor_time_offs PRIMARY KEY (id),
    CONSTRAINT FK_doctor_time_offs_doctor FOREIGN KEY (doctor_id) REFERENCES dbo.doctor_profiles (id),
    CONSTRAINT FK_doctor_time_offs_created_by FOREIGN KEY (created_by) REFERENCES dbo.users (id),
    CONSTRAINT CK_doctor_time_offs_time CHECK (end_at > start_at)
);
GO

CREATE INDEX IX_doctor_time_offs_doctor_range
    ON dbo.doctor_time_offs (doctor_id, start_at, end_at);
GO



CREATE TABLE dbo.service_resources (
    id         BIGINT IDENTITY(1,1) NOT NULL,
    code       VARCHAR(30)          NOT NULL,
    name       NVARCHAR(100)        NOT NULL,
    capacity   INT                  NOT NULL,
    open_time  TIME(0)              NOT NULL,
    close_time TIME(0)              NOT NULL,
    active     BIT                  NOT NULL CONSTRAINT DF_service_resources_active DEFAULT (1),
    created_at DATETIME2(0)         NOT NULL CONSTRAINT DF_service_resources_created_at DEFAULT (SYSDATETIME()),
    updated_at DATETIME2(0)         NOT NULL CONSTRAINT DF_service_resources_updated_at DEFAULT (SYSDATETIME()),
    CONSTRAINT PK_service_resources PRIMARY KEY (id),
    CONSTRAINT UQ_service_resources_code UNIQUE (code),
    CONSTRAINT CK_service_resources_capacity CHECK (capacity > 0),
    CONSTRAINT CK_service_resources_hours CHECK (close_time > open_time)
);
GO

CREATE TABLE dbo.services (
    id               BIGINT IDENTITY(1,1) NOT NULL,
    code             VARCHAR(30)          NOT NULL,
    name             NVARCHAR(100)        NOT NULL,
    service_type     VARCHAR(20)          NOT NULL,
    resource_id      BIGINT               NULL,
    description      NVARCHAR(1000)       NULL,
    price            DECIMAL(18,2)        NOT NULL,
    duration_minutes INT                  NOT NULL,
    image_url        VARCHAR(255)         NULL,
    active           BIT                  NOT NULL CONSTRAINT DF_services_active DEFAULT (1),
    created_at       DATETIME2(0)         NOT NULL CONSTRAINT DF_services_created_at DEFAULT (SYSDATETIME()),
    updated_at       DATETIME2(0)         NOT NULL CONSTRAINT DF_services_updated_at DEFAULT (SYSDATETIME()),
    CONSTRAINT PK_services PRIMARY KEY (id),
    CONSTRAINT UQ_services_code UNIQUE (code),
    CONSTRAINT FK_services_resource FOREIGN KEY (resource_id) REFERENCES dbo.service_resources (id),
    CONSTRAINT CK_services_type CHECK (service_type IN ('VET_EXAM', 'GROOMING')),
    CONSTRAINT CK_services_price CHECK (price >= 0),
    CONSTRAINT CK_services_duration CHECK (duration_minutes > 0 AND duration_minutes % 30 = 0),
    CONSTRAINT CK_services_resource_rule CHECK (
        (service_type = 'VET_EXAM' AND resource_id IS NULL)
        OR (service_type = 'GROOMING' AND resource_id IS NOT NULL)
    )
);
GO

CREATE TABLE dbo.appointments (
    id            BIGINT IDENTITY(1,1) NOT NULL,
    code          VARCHAR(30)          NOT NULL,
    customer_id   BIGINT               NOT NULL,
    pet_id        BIGINT               NOT NULL,
    service_id    BIGINT               NOT NULL,
    doctor_id     BIGINT               NULL,
    resource_id   BIGINT               NULL,
    start_at      DATETIME2(0)         NOT NULL,
    end_at        DATETIME2(0)         NOT NULL,
    status        VARCHAR(20)          NOT NULL,
    price         DECIMAL(18,2)        NOT NULL,
    customer_note NVARCHAR(500)        NULL,
    staff_note    NVARCHAR(500)        NULL,
    cancel_reason NVARCHAR(255)        NULL,
    created_by    BIGINT               NOT NULL,
    confirmed_at  DATETIME2(0)         NULL,
    completed_at  DATETIME2(0)         NULL,
    cancelled_at  DATETIME2(0)         NULL,
    created_at    DATETIME2(0)         NOT NULL CONSTRAINT DF_appointments_created_at DEFAULT (SYSDATETIME()),
    updated_at    DATETIME2(0)         NOT NULL CONSTRAINT DF_appointments_updated_at DEFAULT (SYSDATETIME()),
    CONSTRAINT PK_appointments PRIMARY KEY (id),
    CONSTRAINT UQ_appointments_code UNIQUE (code),
    CONSTRAINT FK_appointments_customer FOREIGN KEY (customer_id) REFERENCES dbo.users (id),
    CONSTRAINT FK_appointments_pet FOREIGN KEY (pet_id) REFERENCES dbo.pets (id),
    CONSTRAINT FK_appointments_service FOREIGN KEY (service_id) REFERENCES dbo.services (id),
    CONSTRAINT FK_appointments_doctor FOREIGN KEY (doctor_id) REFERENCES dbo.doctor_profiles (id),
    CONSTRAINT FK_appointments_resource FOREIGN KEY (resource_id) REFERENCES dbo.service_resources (id),
    CONSTRAINT FK_appointments_created_by FOREIGN KEY (created_by) REFERENCES dbo.users (id),
    CONSTRAINT CK_appointments_time CHECK (end_at > start_at),
    CONSTRAINT CK_appointments_status CHECK (status IN ('PENDING', 'CONFIRMED', 'COMPLETED', 'CANCELLED', 'NO_SHOW')),
    CONSTRAINT CK_appointments_price CHECK (price >= 0),
    CONSTRAINT CK_appointments_target CHECK (
        (doctor_id IS NOT NULL AND resource_id IS NULL)
        OR (doctor_id IS NULL AND resource_id IS NOT NULL)
    )
);
GO

CREATE INDEX IX_appointments_doctor_time
    ON dbo.appointments (doctor_id, start_at, end_at) INCLUDE (status);
GO

CREATE INDEX IX_appointments_resource_time
    ON dbo.appointments (resource_id, start_at, end_at) INCLUDE (status);
GO

CREATE INDEX IX_appointments_pet_time
    ON dbo.appointments (pet_id, start_at, end_at) INCLUDE (status);
GO

CREATE INDEX IX_appointments_customer
    ON dbo.appointments (customer_id, start_at DESC);
GO

CREATE INDEX IX_appointments_status_start
    ON dbo.appointments (status, start_at);
GO

CREATE TABLE dbo.medical_records (
    id             BIGINT IDENTITY(1,1) NOT NULL,
    code           VARCHAR(30)          NOT NULL,
    appointment_id BIGINT               NOT NULL,
    weight_kg      DECIMAL(5,2)         NULL,
    temperature_c  DECIMAL(4,1)         NULL,
    symptoms       NVARCHAR(1000)       NOT NULL,
    diagnosis      NVARCHAR(1000)       NOT NULL,
    treatment      NVARCHAR(2000)       NULL,
    notes          NVARCHAR(1000)       NULL,
    follow_up_date DATE                 NULL,
    created_at     DATETIME2(0)         NOT NULL CONSTRAINT DF_medical_records_created_at DEFAULT (SYSDATETIME()),
    updated_at     DATETIME2(0)         NOT NULL CONSTRAINT DF_medical_records_updated_at DEFAULT (SYSDATETIME()),
    CONSTRAINT PK_medical_records PRIMARY KEY (id),
    CONSTRAINT UQ_medical_records_code UNIQUE (code),
    CONSTRAINT UQ_medical_records_appointment UNIQUE (appointment_id),
    CONSTRAINT FK_medical_records_appointment FOREIGN KEY (appointment_id) REFERENCES dbo.appointments (id),
    CONSTRAINT CK_medical_records_weight CHECK (weight_kg IS NULL OR weight_kg > 0),
    CONSTRAINT CK_medical_records_temp CHECK (temperature_c IS NULL OR (temperature_c BETWEEN 30.0 AND 45.0))
);
GO



CREATE TABLE dbo.categories (
    id           BIGINT IDENTITY(1,1) NOT NULL,
    name         NVARCHAR(100)        NOT NULL,
    slug         VARCHAR(120)         NOT NULL,
    product_type VARCHAR(10)          NOT NULL,
    description  NVARCHAR(500)        NULL,
    active       BIT                  NOT NULL CONSTRAINT DF_categories_active DEFAULT (1),
    created_at   DATETIME2(0)         NOT NULL CONSTRAINT DF_categories_created_at DEFAULT (SYSDATETIME()),
    updated_at   DATETIME2(0)         NOT NULL CONSTRAINT DF_categories_updated_at DEFAULT (SYSDATETIME()),
    CONSTRAINT PK_categories PRIMARY KEY (id),
    CONSTRAINT UQ_categories_name UNIQUE (name),
    CONSTRAINT UQ_categories_slug UNIQUE (slug),
    CONSTRAINT CK_categories_product_type CHECK (product_type IN ('GOODS', 'PET'))
);
GO

CREATE TABLE dbo.products (
    id                BIGINT IDENTITY(1,1) NOT NULL,
    category_id       BIGINT               NOT NULL,
    product_type      VARCHAR(10)          NOT NULL,
    sku               VARCHAR(50)          NOT NULL,
    name              NVARCHAR(200)        NOT NULL,
    slug              VARCHAR(220)         NOT NULL,
    brand             NVARCHAR(100)        NULL,
    short_description NVARCHAR(500)        NULL,
    description       NVARCHAR(MAX)        NULL,
    price             DECIMAL(18,2)        NOT NULL,
    stock_quantity    INT                  NOT NULL,
    image_url         VARCHAR(255)         NULL,
    visible           BIT                  NOT NULL CONSTRAINT DF_products_visible DEFAULT (1),
    created_at        DATETIME2(0)         NOT NULL CONSTRAINT DF_products_created_at DEFAULT (SYSDATETIME()),
    updated_at        DATETIME2(0)         NOT NULL CONSTRAINT DF_products_updated_at DEFAULT (SYSDATETIME()),
    CONSTRAINT PK_products PRIMARY KEY (id),
    CONSTRAINT UQ_products_sku UNIQUE (sku),
    CONSTRAINT UQ_products_slug UNIQUE (slug),
    CONSTRAINT FK_products_category FOREIGN KEY (category_id) REFERENCES dbo.categories (id),
    CONSTRAINT CK_products_product_type CHECK (product_type IN ('GOODS', 'PET')),
    CONSTRAINT CK_products_price CHECK (price >= 0),
    CONSTRAINT CK_products_stock CHECK (stock_quantity >= 0)
);
GO

CREATE INDEX IX_products_type_category_visible
    ON dbo.products (product_type, category_id, visible);
GO

CREATE INDEX IX_products_name
    ON dbo.products (name);
GO

CREATE INDEX IX_products_price
    ON dbo.products (price);
GO

CREATE INDEX IX_products_stock
    ON dbo.products (stock_quantity);
GO

CREATE TABLE dbo.product_pet_details (
    id          BIGINT IDENTITY(1,1) NOT NULL,
    product_id  BIGINT               NOT NULL,
    species     VARCHAR(20)          NOT NULL,
    breed       NVARCHAR(100)        NOT NULL,
    gender      VARCHAR(10)          NOT NULL,
    age_months  INT                  NOT NULL,
    color       NVARCHAR(50)         NULL,
    vaccinated  BIT                  NOT NULL CONSTRAINT DF_product_pet_details_vaccinated DEFAULT (0),
    dewormed    BIT                  NOT NULL CONSTRAINT DF_product_pet_details_dewormed DEFAULT (0),
    health_note NVARCHAR(500)        NULL,
    CONSTRAINT PK_product_pet_details PRIMARY KEY (id),
    CONSTRAINT UQ_product_pet_details_product UNIQUE (product_id),
    CONSTRAINT FK_product_pet_details_product FOREIGN KEY (product_id) REFERENCES dbo.products (id) ON DELETE CASCADE,
    CONSTRAINT CK_product_pet_details_species CHECK (species IN ('DOG', 'CAT', 'BIRD', 'RABBIT', 'HAMSTER', 'OTHER')),
    CONSTRAINT CK_product_pet_details_gender CHECK (gender IN ('MALE', 'FEMALE', 'UNKNOWN')),
    CONSTRAINT CK_product_pet_details_age CHECK (age_months >= 0)
);
GO

CREATE INDEX IX_product_pet_details_species_breed
    ON dbo.product_pet_details (species, breed);
GO

CREATE TABLE dbo.carts (
    id         BIGINT IDENTITY(1,1) NOT NULL,
    user_id    BIGINT               NOT NULL,
    updated_at DATETIME2(0)         NOT NULL CONSTRAINT DF_carts_updated_at DEFAULT (SYSDATETIME()),
    CONSTRAINT PK_carts PRIMARY KEY (id),
    CONSTRAINT UQ_carts_user UNIQUE (user_id),
    CONSTRAINT FK_carts_user FOREIGN KEY (user_id) REFERENCES dbo.users (id)
);
GO

CREATE TABLE dbo.cart_items (
    id         BIGINT IDENTITY(1,1) NOT NULL,
    cart_id    BIGINT               NOT NULL,
    product_id BIGINT               NOT NULL,
    quantity   INT                  NOT NULL,
    added_at   DATETIME2(0)         NOT NULL CONSTRAINT DF_cart_items_added_at DEFAULT (SYSDATETIME()),
    CONSTRAINT PK_cart_items PRIMARY KEY (id),
    CONSTRAINT UQ_cart_items_cart_product UNIQUE (cart_id, product_id),
    CONSTRAINT FK_cart_items_cart FOREIGN KEY (cart_id) REFERENCES dbo.carts (id) ON DELETE CASCADE,
    CONSTRAINT FK_cart_items_product FOREIGN KEY (product_id) REFERENCES dbo.products (id),
    CONSTRAINT CK_cart_items_quantity CHECK (quantity > 0)
);
GO

CREATE TABLE dbo.promotions (
    id                  BIGINT IDENTITY(1,1) NOT NULL,
    code                VARCHAR(30)          NOT NULL,
    name                NVARCHAR(150)        NOT NULL,
    description         NVARCHAR(500)        NULL,
    discount_type       VARCHAR(10)          NOT NULL,
    discount_value      DECIMAL(18,2)        NOT NULL,
    max_discount_amount DECIMAL(18,2)        NULL,
    min_order_amount    DECIMAL(18,2)        NOT NULL CONSTRAINT DF_promotions_min_order DEFAULT (0),
    start_at            DATETIME2(0)         NOT NULL,
    end_at              DATETIME2(0)         NOT NULL,
    usage_limit         INT                  NULL,
    used_count          INT                  NOT NULL CONSTRAINT DF_promotions_used_count DEFAULT (0),
    per_user_limit      INT                  NOT NULL CONSTRAINT DF_promotions_per_user DEFAULT (1),
    active              BIT                  NOT NULL CONSTRAINT DF_promotions_active DEFAULT (1),
    created_at          DATETIME2(0)         NOT NULL CONSTRAINT DF_promotions_created_at DEFAULT (SYSDATETIME()),
    updated_at          DATETIME2(0)         NOT NULL CONSTRAINT DF_promotions_updated_at DEFAULT (SYSDATETIME()),
    CONSTRAINT PK_promotions PRIMARY KEY (id),
    CONSTRAINT UQ_promotions_code UNIQUE (code),
    CONSTRAINT CK_promotions_discount_type CHECK (discount_type IN ('PERCENT', 'FIXED')),
    CONSTRAINT CK_promotions_discount_value CHECK (
        discount_value > 0 AND (discount_type <> 'PERCENT' OR discount_value <= 100)
    ),
    CONSTRAINT CK_promotions_max_discount CHECK (max_discount_amount IS NULL OR max_discount_amount > 0),
    CONSTRAINT CK_promotions_min_order CHECK (min_order_amount >= 0),
    CONSTRAINT CK_promotions_dates CHECK (end_at > start_at),
    CONSTRAINT CK_promotions_usage_limit CHECK (usage_limit IS NULL OR usage_limit > 0),
    CONSTRAINT CK_promotions_used_count CHECK (used_count >= 0),
    CONSTRAINT CK_promotions_per_user CHECK (per_user_limit > 0)
);
GO

CREATE TABLE dbo.orders (
    id                 BIGINT IDENTITY(1,1) NOT NULL,
    code               VARCHAR(30)          NOT NULL,
    customer_id        BIGINT               NOT NULL,
    promotion_id       BIGINT               NULL,
    receiver_name      NVARCHAR(100)        NOT NULL,
    receiver_phone     VARCHAR(15)          NOT NULL,
    fulfillment_method VARCHAR(20)          NOT NULL,
    shipping_address   NVARCHAR(255)        NULL,
    pickup_at          DATETIME2(0)         NULL,
    note               NVARCHAR(500)        NULL,
    subtotal           DECIMAL(18,2)        NOT NULL,
    discount_amount    DECIMAL(18,2)        NOT NULL CONSTRAINT DF_orders_discount DEFAULT (0),
    shipping_fee       DECIMAL(18,2)        NOT NULL CONSTRAINT DF_orders_shipping_fee DEFAULT (0),
    total_amount       DECIMAL(18,2)        NOT NULL,
    payment_method     VARCHAR(20)          NOT NULL,
    payment_status     VARCHAR(20)          NOT NULL,
    status             VARCHAR(20)          NOT NULL,
    cancel_reason      NVARCHAR(255)        NULL,
    cancelled_by       BIGINT               NULL,
    confirmed_at       DATETIME2(0)         NULL,
    shipped_at         DATETIME2(0)         NULL,
    delivered_at       DATETIME2(0)         NULL,
    completed_at       DATETIME2(0)         NULL,
    cancelled_at       DATETIME2(0)         NULL,
    created_at         DATETIME2(0)         NOT NULL CONSTRAINT DF_orders_created_at DEFAULT (SYSDATETIME()),
    updated_at         DATETIME2(0)         NOT NULL CONSTRAINT DF_orders_updated_at DEFAULT (SYSDATETIME()),
    CONSTRAINT PK_orders PRIMARY KEY (id),
    CONSTRAINT UQ_orders_code UNIQUE (code),
    CONSTRAINT FK_orders_customer FOREIGN KEY (customer_id) REFERENCES dbo.users (id),
    CONSTRAINT FK_orders_promotion FOREIGN KEY (promotion_id) REFERENCES dbo.promotions (id),
    CONSTRAINT FK_orders_cancelled_by FOREIGN KEY (cancelled_by) REFERENCES dbo.users (id),
    CONSTRAINT CK_orders_fulfillment CHECK (fulfillment_method IN ('DELIVERY', 'IN_STORE')),
    CONSTRAINT CK_orders_subtotal CHECK (subtotal >= 0),
    CONSTRAINT CK_orders_discount CHECK (discount_amount >= 0),
    CONSTRAINT CK_orders_shipping_fee CHECK (shipping_fee >= 0),
    CONSTRAINT CK_orders_total CHECK (total_amount >= 0),
    CONSTRAINT CK_orders_payment_method CHECK (payment_method IN ('COD', 'PAY_AT_STORE')),
    CONSTRAINT CK_orders_payment_status CHECK (payment_status IN ('UNPAID', 'PAID', 'REFUNDED')),
    CONSTRAINT CK_orders_status CHECK (status IN ('PENDING', 'CONFIRMED', 'SHIPPING', 'DELIVERED', 'COMPLETED', 'CANCELLED')),
    CONSTRAINT CK_orders_delivery CHECK (
        (fulfillment_method = 'DELIVERY'
            AND payment_method = 'COD'
            AND shipping_address IS NOT NULL
            AND status IN ('PENDING', 'CONFIRMED', 'SHIPPING', 'DELIVERED', 'CANCELLED'))
        OR (fulfillment_method = 'IN_STORE'
            AND payment_method = 'PAY_AT_STORE'
            AND pickup_at IS NOT NULL
            AND shipping_fee = 0
            AND status IN ('PENDING', 'CONFIRMED', 'COMPLETED', 'CANCELLED'))
    )
);
GO

CREATE INDEX IX_orders_customer_created
    ON dbo.orders (customer_id, created_at DESC);
GO

CREATE INDEX IX_orders_status_created
    ON dbo.orders (status, created_at);
GO

CREATE INDEX IX_orders_fulfillment_status
    ON dbo.orders (fulfillment_method, status);
GO

CREATE TABLE dbo.order_items (
    id           BIGINT IDENTITY(1,1) NOT NULL,
    order_id     BIGINT               NOT NULL,
    product_id   BIGINT               NOT NULL,
    product_name NVARCHAR(200)        NOT NULL,
    unit_price   DECIMAL(18,2)        NOT NULL,
    quantity     INT                  NOT NULL,
    line_total   DECIMAL(18,2)        NOT NULL,
    CONSTRAINT PK_order_items PRIMARY KEY (id),
    CONSTRAINT UQ_order_items_order_product UNIQUE (order_id, product_id),
    CONSTRAINT FK_order_items_order FOREIGN KEY (order_id) REFERENCES dbo.orders (id) ON DELETE CASCADE,
    CONSTRAINT FK_order_items_product FOREIGN KEY (product_id) REFERENCES dbo.products (id),
    CONSTRAINT CK_order_items_unit_price CHECK (unit_price >= 0),
    CONSTRAINT CK_order_items_quantity CHECK (quantity > 0),
    CONSTRAINT CK_order_items_line_total CHECK (line_total >= 0)
);
GO

CREATE TABLE dbo.promotion_usages (
    id              BIGINT IDENTITY(1,1) NOT NULL,
    promotion_id    BIGINT               NOT NULL,
    user_id         BIGINT               NOT NULL,
    order_id        BIGINT               NOT NULL,
    discount_amount DECIMAL(18,2)        NOT NULL,
    used_at         DATETIME2(0)         NOT NULL CONSTRAINT DF_promotion_usages_used_at DEFAULT (SYSDATETIME()),
    CONSTRAINT PK_promotion_usages PRIMARY KEY (id),
    CONSTRAINT UQ_promotion_usages_order UNIQUE (order_id),
    CONSTRAINT FK_promotion_usages_promotion FOREIGN KEY (promotion_id) REFERENCES dbo.promotions (id),
    CONSTRAINT FK_promotion_usages_user FOREIGN KEY (user_id) REFERENCES dbo.users (id),
    CONSTRAINT FK_promotion_usages_order FOREIGN KEY (order_id) REFERENCES dbo.orders (id),
    CONSTRAINT CK_promotion_usages_discount CHECK (discount_amount >= 0)
);
GO

CREATE INDEX IX_promotion_usages_promo_user
    ON dbo.promotion_usages (promotion_id, user_id);
GO



CREATE TABLE dbo.expense_categories (
    id          BIGINT IDENTITY(1,1) NOT NULL,
    name        NVARCHAR(100)        NOT NULL,
    description NVARCHAR(500)        NULL,
    active      BIT                  NOT NULL CONSTRAINT DF_expense_categories_active DEFAULT (1),
    created_at  DATETIME2(0)         NOT NULL CONSTRAINT DF_expense_categories_created_at DEFAULT (SYSDATETIME()),
    updated_at  DATETIME2(0)         NOT NULL CONSTRAINT DF_expense_categories_updated_at DEFAULT (SYSDATETIME()),
    CONSTRAINT PK_expense_categories PRIMARY KEY (id),
    CONSTRAINT UQ_expense_categories_name UNIQUE (name)
);
GO

CREATE TABLE dbo.expenses (
    id           BIGINT IDENTITY(1,1) NOT NULL,
    category_id  BIGINT               NOT NULL,
    title        NVARCHAR(200)        NOT NULL,
    amount       DECIMAL(18,2)        NOT NULL,
    expense_date DATE                 NOT NULL,
    note         NVARCHAR(500)        NULL,
    created_by   BIGINT               NOT NULL,
    created_at   DATETIME2(0)         NOT NULL CONSTRAINT DF_expenses_created_at DEFAULT (SYSDATETIME()),
    updated_at   DATETIME2(0)         NOT NULL CONSTRAINT DF_expenses_updated_at DEFAULT (SYSDATETIME()),
    CONSTRAINT PK_expenses PRIMARY KEY (id),
    CONSTRAINT FK_expenses_category FOREIGN KEY (category_id) REFERENCES dbo.expense_categories (id),
    CONSTRAINT FK_expenses_created_by FOREIGN KEY (created_by) REFERENCES dbo.users (id),
    CONSTRAINT CK_expenses_amount CHECK (amount > 0)
);
GO

CREATE INDEX IX_expenses_date
    ON dbo.expenses (expense_date);
GO



-- V2__clinical_workflow_and_audit.sql
ALTER TABLE dbo.appointments ADD version BIGINT NOT NULL CONSTRAINT DF_appointments_version DEFAULT 0;
GO
ALTER TABLE dbo.orders ADD version BIGINT NOT NULL CONSTRAINT DF_orders_version DEFAULT 0;
GO
ALTER TABLE dbo.medical_records ADD version BIGINT NOT NULL CONSTRAINT DF_medical_records_version DEFAULT 0;
GO
ALTER TABLE dbo.products ADD version BIGINT NOT NULL CONSTRAINT DF_products_version DEFAULT 0;
GO
ALTER TABLE dbo.doctor_schedules ADD version BIGINT NOT NULL CONSTRAINT DF_doctor_schedules_version DEFAULT 0;
GO
ALTER TABLE dbo.users ADD version BIGINT NOT NULL CONSTRAINT DF_users_version DEFAULT 0;
GO
ALTER TABLE dbo.appointments ADD checked_in_at DATETIME2(0) NULL, paid_at DATETIME2(0) NULL;
GO
ALTER TABLE dbo.appointments DROP CONSTRAINT CK_appointments_status;
GO
ALTER TABLE dbo.appointments ADD CONSTRAINT CK_appointments_status CHECK (status IN ('PENDING','CONFIRMED','CHECKED_IN','IN_PROGRESS','COMPLETED','CANCELLED','NO_SHOW'));
GO
ALTER TABLE dbo.medical_records ADD finalized BIT NOT NULL CONSTRAINT DF_medical_finalized DEFAULT 0, finalized_at DATETIME2(0) NULL;
GO
UPDATE dbo.medical_records SET finalized=1, finalized_at=updated_at;
GO
CREATE TABLE dbo.audit_events (id BIGINT IDENTITY PRIMARY KEY, action VARCHAR(80) NOT NULL, target_type VARCHAR(80) NOT NULL, target_id BIGINT NULL, actor_id BIGINT NULL, detail NVARCHAR(500) NULL, created_at DATETIME2(0) NOT NULL, updated_at DATETIME2(0) NOT NULL);
GO
CREATE TABLE dbo.medical_record_revisions (id BIGINT IDENTITY PRIMARY KEY, record_id BIGINT NOT NULL, author_id BIGINT NOT NULL, reason NVARCHAR(255) NOT NULL, snapshot NVARCHAR(6000) NOT NULL, created_at DATETIME2(0) NOT NULL, updated_at DATETIME2(0) NOT NULL, CONSTRAINT FK_revision_record FOREIGN KEY(record_id) REFERENCES dbo.medical_records(id));
GO
CREATE TABLE dbo.clinic_receipts (id BIGINT IDENTITY PRIMARY KEY, appointment_id BIGINT NOT NULL UNIQUE, received_by BIGINT NOT NULL, amount DECIMAL(18,2) NOT NULL, refunded_at DATETIME2(0) NULL, refund_reason NVARCHAR(255) NULL, created_at DATETIME2(0) NOT NULL, updated_at DATETIME2(0) NOT NULL, CONSTRAINT FK_receipt_appointment FOREIGN KEY(appointment_id) REFERENCES dbo.appointments(id), CONSTRAINT CK_receipt_amount CHECK(amount>=0));
GO
CREATE INDEX IX_audit_target ON dbo.audit_events(target_type,target_id);
GO
CREATE INDEX IX_appointment_paid_at ON dbo.appointments(paid_at);
GO

-- V3__explicit_payments.sql
ALTER TABLE dbo.appointments ADD payment_status VARCHAR(20) NOT NULL CONSTRAINT DF_appointment_payment DEFAULT 'UNPAID';
GO
ALTER TABLE dbo.orders ADD paid_at DATETIME2(0) NULL, refunded_at DATETIME2(0) NULL, refund_reason NVARCHAR(255) NULL;
GO
UPDATE dbo.orders SET paid_at=COALESCE(delivered_at,completed_at,updated_at) WHERE payment_status IN ('PAID','REFUNDED');
GO
UPDATE dbo.orders SET refunded_at=updated_at WHERE payment_status='REFUNDED';
GO
CREATE INDEX IX_order_paid_at ON dbo.orders(paid_at);
GO
ALTER TABLE dbo.appointments ADD CONSTRAINT CK_appointment_payment_status CHECK(payment_status IN ('UNPAID','PAID','REFUNDED'));
GO
ALTER TABLE dbo.clinic_receipts ADD CONSTRAINT FK_receipt_received_by FOREIGN KEY(received_by) REFERENCES dbo.users(id);
GO
ALTER TABLE dbo.medical_record_revisions ADD CONSTRAINT FK_revision_author FOREIGN KEY(author_id) REFERENCES dbo.doctor_profiles(id);
GO
