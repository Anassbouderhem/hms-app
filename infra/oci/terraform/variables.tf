variable "tenancy_ocid" { type = string }
variable "compartment_id" { type = string }
variable "region" {
  type    = string
  default = "eu-paris-1"
}
variable "project_name" {
  type    = string
  default = "hms"
}
variable "kubernetes_version" { type = string }
variable "node_image_id" { type = string }
variable "node_shape" {
  type    = string
  default = "VM.Standard.E4.Flex"
}
variable "node_ocpus" {
  type    = number
  default = 2
}
variable "node_memory_gbs" {
  type    = number
  default = 16
}
variable "node_pool_size" {
  type    = number
  default = 2
}
variable "object_storage_bucket" {
  type    = string
  default = "hms-documents"
}
variable "database_host" {
  type        = string
  description = "Private endpoint of the managed PostgreSQL database."
}
