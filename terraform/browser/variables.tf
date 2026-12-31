variable "project" {
  type    = string
  default = "flock-community"
}

variable "region" {
  type    = string
  default = "europe-west1"
}

variable "deployer" {
  description = "Email of the service account that the GitHub deploy uses (the secret GCP_SA_EMAIL). It puts new images on the services"
  type        = string

  validation {
    condition     = endswith(var.deployer, ".gserviceaccount.com")
    error_message = "The deployer is the email of a service account, without \"serviceAccount:\" in front."
  }
}

variable "services" {
  description = "The browser services by name, each with the Cloud Run service of the app that may call it"
  type        = map(string)
  default = {
    "workday-browser"         = "workday-app"
    "workday-browser-develop" = "workday-app-develop"
  }
}
