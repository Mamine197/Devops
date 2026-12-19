output "namespace" {
  description = "Namespace Kubernetes provisionné"
  value       = kubernetes_namespace.teampilot.metadata[0].name
}

output "config_map_name" {
  description = "Nom du ConfigMap"
  value       = kubernetes_config_map.teampilot_config.metadata[0].name
}
