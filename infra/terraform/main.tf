terraform {
  required_version = ">= 1.6.0"
  required_providers {
    kubernetes = {
      source  = "hashicorp/kubernetes"
      version = "~> 2.30"
    }
  }
}

provider "kubernetes" {
  config_path = var.kubeconfig_path
}

resource "kubernetes_namespace" "teampilot" {
  metadata {
    name = var.namespace
    labels = {
      managed-by = "terraform"
      project    = "teampilot-ai"
    }
  }
}

resource "kubernetes_config_map" "teampilot_config" {
  metadata {
    name      = "teampilot-config"
    namespace = kubernetes_namespace.teampilot.metadata[0].name
  }

  data = {
    MYSQL_HOST           = "mysql"
    MYSQL_PORT           = "3306"
    MYSQL_DATABASE       = var.mysql_database
    AI_PROVIDER          = var.ai_provider
    CORS_ALLOWED_ORIGINS = var.cors_allowed_origins
  }
}

resource "kubernetes_secret" "teampilot_secrets" {
  metadata {
    name      = "teampilot-secrets"
    namespace = kubernetes_namespace.teampilot.metadata[0].name
  }

  type = "Opaque"

  data = {
    MYSQL_USER          = var.mysql_user
    MYSQL_PASSWORD      = var.mysql_password
    MYSQL_ROOT_PASSWORD = var.mysql_root_password
    JWT_SECRET          = var.jwt_secret
    AI_API_KEY          = var.ai_api_key
  }
}
