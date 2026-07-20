output "application_public_ip" {
  value = aws_instance.application.public_ip
}

output "exports_bucket" {
  value = aws_s3_bucket.exports.bucket
}

output "database_endpoint" {
  value = aws_db_instance.database.endpoint
}
