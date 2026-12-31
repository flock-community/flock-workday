# The browser service of Workday, for production and for the test environment: a Chrome in a container of its own,
# which only the app may call. See "Browser service" in the readme.

provider "google" {
  project = var.project
  region  = var.region
}

# The app itself is not managed here: it is only read, to know which service account it runs as
data "google_cloud_run_v2_service" "app" {
  for_each = var.services
  name     = each.value
  location = var.region
}

data "google_project" "project" {
  project_id = var.project
}

locals {
  # A service without a service account of its own runs as the default one of Compute Engine
  callers = {
    for browser, app in data.google_cloud_run_v2_service.app : browser => coalesce(
      try(app.template[0].service_account, null),
      "${data.google_project.project.number}-compute@developer.gserviceaccount.com",
    )
  }
}

# The browser runs as an account without any role: what gets hold of Chrome can do nothing in this project
resource "google_service_account" "browser" {
  for_each     = var.services
  account_id   = each.key
  display_name = "Browser service of Workday, without rights"
}

resource "google_cloud_run_v2_service" "browser" {
  for_each = var.services
  name     = each.key
  location = var.region

  template {
    service_account       = google_service_account.browser[each.key].email
    execution_environment = "EXECUTION_ENVIRONMENT_GEN2"
    # One session per container: a session is one connection, with a Chrome of its own
    max_instance_request_concurrency = 1
    timeout                          = "900s"

    scaling {
      min_instance_count = 0
      max_instance_count = 3
    }

    containers {
      # Only to start with: the deploy jobs put the image of each version on the service
      image = "us-docker.pkg.dev/cloudrun/container/hello"

      resources {
        limits = {
          cpu    = "2"
          memory = "2Gi"
        }
      }
    }
  }

  lifecycle {
    # What docker/browser/deploy.sh changes: without this, an apply would put the first image back
    ignore_changes = [
      client,
      client_version,
      template[0].containers[0].image,
    ]
  }
}

# Only the app may call the browser. This is the whole list: an account that is added by hand is removed again
resource "google_cloud_run_v2_service_iam_binding" "caller" {
  for_each = var.services
  name     = google_cloud_run_v2_service.browser[each.key].name
  location = var.region
  role     = "roles/run.invoker"
  members  = ["serviceAccount:${local.callers[each.key]}"]
}

# To put an image on a service, the deploy must be allowed to run it as the account of that service
resource "google_service_account_iam_member" "deployer" {
  for_each           = var.services
  service_account_id = google_service_account.browser[each.key].name
  role               = "roles/iam.serviceAccountUser"
  member             = "serviceAccount:${var.deployer}"
}
