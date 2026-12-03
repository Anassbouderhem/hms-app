output "vcn_id" { value = oci_core_vcn.hms.id }
output "oke_cluster_id" { value = oci_containerengine_cluster.hms.id }
output "ocir_repository" { value = oci_artifacts_container_repository.services.display_name }
output "object_storage_namespace" { value = data.oci_objectstorage_namespace.current.namespace }
output "object_storage_bucket" { value = oci_objectstorage_bucket.documents.name }
output "database_host" { value = var.database_host }
output "oke_nodes_dynamic_group" { value = oci_identity_dynamic_group.oke_nodes.name }
