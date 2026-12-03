data "oci_identity_availability_domains" "ads" {
  compartment_id = var.tenancy_ocid
}

data "oci_core_services" "all" {
  filter {
    name   = "name"
    values = ["All .* Services In Oracle Services Network"]
  }
}

resource "oci_core_vcn" "hms" {
  compartment_id = var.compartment_id
  display_name   = "${var.project_name}-vcn"
  cidr_blocks    = ["10.20.0.0/16"]
  dns_label      = "hmsvcn"
}

resource "oci_core_internet_gateway" "hms" {
  compartment_id = var.compartment_id
  vcn_id         = oci_core_vcn.hms.id
  display_name   = "${var.project_name}-igw"
}

resource "oci_core_nat_gateway" "hms" {
  compartment_id = var.compartment_id
  vcn_id         = oci_core_vcn.hms.id
  display_name   = "${var.project_name}-nat"
}

resource "oci_core_service_gateway" "hms" {
  compartment_id = var.compartment_id
  vcn_id         = oci_core_vcn.hms.id
  display_name   = "${var.project_name}-service-gateway"
  services { service_id = data.oci_core_services.all.services[0].id }
}

resource "oci_core_route_table" "public" {
  compartment_id = var.compartment_id
  vcn_id         = oci_core_vcn.hms.id
  display_name   = "${var.project_name}-public-routes"
  route_rules {
    destination       = "0.0.0.0/0"
    network_entity_id = oci_core_internet_gateway.hms.id
  }
}

resource "oci_core_route_table" "private" {
  compartment_id = var.compartment_id
  vcn_id         = oci_core_vcn.hms.id
  display_name   = "${var.project_name}-private-routes"
  route_rules {
    destination       = "0.0.0.0/0"
    network_entity_id = oci_core_nat_gateway.hms.id
  }
  route_rules {
    destination       = data.oci_core_services.all.services[0].cidr_block
    destination_type  = "SERVICE_CIDR_BLOCK"
    network_entity_id = oci_core_service_gateway.hms.id
  }
}

resource "oci_core_subnet" "load_balancer" {
  compartment_id = var.compartment_id
  vcn_id         = oci_core_vcn.hms.id
  cidr_block     = "10.20.10.0/24"
  display_name   = "${var.project_name}-lb-public"
  route_table_id = oci_core_route_table.public.id
  dns_label      = "hmslb"
}

resource "oci_core_subnet" "oke_endpoint" {
  compartment_id = var.compartment_id
  vcn_id         = oci_core_vcn.hms.id
  cidr_block     = "10.20.20.0/24"
  display_name   = "${var.project_name}-oke-endpoint"
  route_table_id = oci_core_route_table.private.id
  prohibit_public_ip_on_vnic = true
  dns_label      = "hmsapi"
}

resource "oci_core_subnet" "oke_nodes" {
  compartment_id = var.compartment_id
  vcn_id         = oci_core_vcn.hms.id
  cidr_block     = "10.20.30.0/24"
  display_name   = "${var.project_name}-oke-nodes"
  route_table_id = oci_core_route_table.private.id
  prohibit_public_ip_on_vnic = true
  dns_label      = "hmsnodes"
}
