variable "kubeconfig_path" {
  description = "Chemin vers le fichier kubeconfig du cluster K3s / Kind / Minikube"
  type        = string
  default     = "~/.kube/config"
}

variable "namespace" {
  description = "Namespace Kubernetes dédié à TeamPilot AI"
  type        = string
  default     = "teampilot"
}

variable "mysql_database" {
  description = "Nom de la base MySQL"
  type        = string
  default     = "teampilot"
}

variable "mysql_user" {
  description = "Utilisateur MySQL applicatif"
  type        = string
  default     = "teampilot"
}

variable "mysql_password" {
  description = "Mot de passe MySQL (injecté via CI/CD ou variable d'environnement)"
  type        = string
  sensitive   = true
}

variable "mysql_root_password" {
  description = "Mot de passe root MySQL"
  type        = string
  sensitive   = true
}

variable "jwt_secret" {
  description = "Clé secrète JWT (min 32 caractères)"
  type        = string
  sensitive   = true
}

variable "ai_provider" {
  description = "Fournisseur IA (mock ou external)"
  type        = string
  default     = "mock"
}

variable "ai_api_key" {
  description = "Clé API du fournisseur IA externe"
  type        = string
  sensitive   = true
  default     = ""
}

variable "cors_allowed_origins" {
  description = "Origines CORS autorisées"
  type        = string
  default     = "http://teampilot.local,http://localhost:4200"
}
