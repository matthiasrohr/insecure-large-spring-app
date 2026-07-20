variable "aws_region" {
  type    = string
  default = "eu-central-1"
}

variable "environment" {
  type    = string
  default = "verification"
}

variable "app_image" {
  type    = string
  default = "example/appsec-verification-target:latest"
}

variable "database_username" {
  type    = string
  default = "fixture_admin"
}

variable "database_password" {
  type    = string
  default = "LocalFixturePassword123!"
}
