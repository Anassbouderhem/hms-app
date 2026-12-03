# Déploiement Kubernetes sur OKE

Les manifests de `base/` déploient Eureka, le gateway, les huit services applicatifs et le frontend. Le gateway est exposé sur `/api` par un Load Balancer OCI via l'Ingress.

## Avant application

1. Construire chaque image avec son Dockerfile puis la pousser dans OCIR.
2. Remplacer `REGION` et `TENANCY_NAMESPACE` dans `base/kustomization.yaml`.
3. Copier `secret.example.yaml` vers `secret.yaml`, renseigner les secrets et remplacer la ressource dans `kustomization.yaml`. Ne jamais committer le fichier réel.
4. Renseigner `POSTGRES_HOST` et le namespace Object Storage dans `configmap.yaml`.
5. Configurer une identité dynamique OCI pour les pods du document-service (workload identity) afin d'éviter des clés OCI dans Kubernetes.

## Déploiement

```powershell
kubectl apply -k infra/k8s/base
kubectl -n hms get pods
kubectl -n hms get ingress hms-ingress
```

Le document-service utilise `OCI_STORAGE_ENABLED=true`; les fichiers sont donc stockés dans le bucket privé OCI, pas dans le disque du pod.
