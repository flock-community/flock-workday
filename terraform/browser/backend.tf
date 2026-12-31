# A state of its own, next to that of ../ in the same bucket: a plan here never touches the app or the database
terraform {
  required_version = ">= 1.5"

  required_providers {
    google = {
      source  = "hashicorp/google"
      version = "~> 8.12"
    }
  }

  backend "gcs" {
    bucket = "workday-terraform-state"
    prefix = "terraform/browser"
  }
}
