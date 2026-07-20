variable "aws_region" {
  type    = string
  default = "eu-central-1"
}

variable "environment" {
  type    = string
  default = "verification"
}

variable "trusted_ingress_cidr" {
  type = string
}

variable "database_username" {
  type    = string
  default = "fixture_admin"
}

variable "database_password" {
  type      = string
  sensitive = true
}
