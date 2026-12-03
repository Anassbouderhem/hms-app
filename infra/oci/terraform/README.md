# Terraform OCI

Cette configuration prépare le socle OCI : VCN, subnets privés/publics, NAT, service gateway, cluster OKE, node pool, dépôt OCIR et bucket Object Storage privé.

Elle crée également un dynamic group IAM pour que les nœuds OKE puissent accéder au bucket de documents avec Instance Principals, sans stocker de clé OCI dans l'application.

## Utilisation

1. Pour un déploiement depuis OCI, créer un stack dans Resource Manager. Pour un déploiement local, configurer `~/.oci/config` ou les variables OCI_*.
2. Copier `terraform.tfvars.example` vers `terraform.tfvars`.
3. Remplacer toutes les valeurs `REPLACE_ME`.
4. Exécuter :

```powershell
terraform init
terraform fmt -check
terraform validate
terraform plan -out hms.plan
terraform apply hms.plan
```

`terraform.tfvars`, les fichiers `.tfstate` et les clés privées ne doivent jamais être commités. Le PostgreSQL est volontairement laissé comme endpoint variable : il devra être fourni par le service PostgreSQL OCI retenu.

Le cluster OKE utilise un endpoint privé. Les commandes `kubectl` devront être exécutées depuis OCI Cloud Shell, un bastion OCI ou un réseau connecté à la VCN.
