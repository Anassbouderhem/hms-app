terraform {
  # OCI Cloud Shell currently provides Terraform 1.5.x.
  # The configuration does not require a Terraform 1.6-only feature.
  required_version = ">= 1.5.7"

  required_providers {
    oci = {
      source  = "oracle/oci"
      version = "~> 6.0"
    }
  }
}

provider "oci" {
  # Resource Manager supplies OCI authentication for stack jobs.
  # Local Terraform can still use ~/.oci/config or OCI_* environment variables.
  region = var.region
}
