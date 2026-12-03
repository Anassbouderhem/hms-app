resource "oci_identity_dynamic_group" "oke_nodes" {
  compartment_id = var.tenancy_ocid
  name           = "${var.project_name}-oke-nodes"
  description    = "OKE worker nodes allowed to access the HMS Object Storage bucket"
  matching_rule  = "instance.compartment.id = '${var.compartment_id}'"
}

resource "oci_identity_policy" "document_storage" {
  compartment_id = var.compartment_id
  name           = "${var.project_name}-document-storage"
  description    = "Allow HMS OKE nodes to manage medical document objects"
  statements = [
    "Allow dynamic-group ${oci_identity_dynamic_group.oke_nodes.name} to manage objects in compartment id ${var.compartment_id} where target.bucket.name='${var.object_storage_bucket}'"
  ]
}
