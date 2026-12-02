#!/bin/bash

export DB_URL='jdbc:postgresql://localhost:5432/wellsync'
export DB_USER='wellsyncuser'
read -rs 'DB_PASSWORD?PostgreSQL password: '
export DB_PASSWORD
printf '\n'

./mvnw spring-boot:run

