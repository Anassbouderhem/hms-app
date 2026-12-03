resource "oci_artifacts_container_repository" "services" {
  compartment_id = var.compartment_id
  display_name   = "${var.project_name}/services"
  is_immutable   = false
}

resource "oci_objectstorage_bucket" "documents" {
  compartment_id = var.compartment_id
  name           = var.object_storage_bucket
  namespace      = data.oci_objectstorage_namespace.current.namespace
  access_type    = "NoPublicAccess"
  storage_tier   = "Standard"
  versioning     = "Enabled"
  auto_tiering   = "Disabled"
}

data "oci_objectstorage_namespace" "current" {
  compartment_id = var.compartment_id
}
