resource "oci_containerengine_cluster" "hms" {
  compartment_id     = var.compartment_id
  kubernetes_version  = var.kubernetes_version
  name               = "${var.project_name}-oke"
  vcn_id             = oci_core_vcn.hms.id

  endpoint_config {
    is_public_ip_enabled = false
    subnet_id             = oci_core_subnet.oke_endpoint.id
  }

  options {
    add_ons {
      is_kubernetes_dashboard_enabled = false
      is_tiller_enabled                = false
    }
    admission_controller_options {
      is_pod_security_policy_enabled = false
    }
  }
}

resource "oci_containerengine_node_pool" "hms" {
  cluster_id         = oci_containerengine_cluster.hms.id
  compartment_id     = var.compartment_id
  kubernetes_version = var.kubernetes_version
  name               = "${var.project_name}-nodes"

  node_config_details {
    size = var.node_pool_size
    node_shape = var.node_shape
    node_shape_config {
      ocpus         = var.node_ocpus
      memory_in_gbs = var.node_memory_gbs
    }
    node_source_details {
      image_id   = var.node_image_id
      source_type = "IMAGE"
    }
    dynamic "placement_configs" {
      for_each = data.oci_identity_availability_domains.ads.availability_domains
      content {
        availability_domain = placement_configs.value.name
        subnet_id           = oci_core_subnet.oke_nodes.id
      }
    }
  }
}
