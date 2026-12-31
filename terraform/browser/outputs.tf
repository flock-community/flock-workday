output "urls" {
  description = "The address of each browser service. The deploy jobs give it to the app as BROWSER_URL"
  value       = { for name, service in google_cloud_run_v2_service.browser : name => service.uri }
}

output "callers" {
  description = "The service account that may call each browser service"
  value       = local.callers
}
