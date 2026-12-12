# Bắt đầu: ELB for Envoy với Kubernetes

> Nguồn: [Getting started](https://docs.aws.amazon.com/elasticloadbalancing/latest/elbproxy/kubernetes-get-started.html)

Hướng dẫn này cài đặt controller, rồi triển khai một ứng dụng mẫu và expose nó qua một Gateway chạy trên ELB for Envoy proxy. Bạn sẽ: cấp quyền cho controller, cài controller cùng Envoy Gateway, rồi tạo **EnvoyProxy** và **GatewayClass**, một **echo backend**, một **Gateway** và **HTTPRoute**, và một **ELBProxyConfiguration** để báo controller tạo proxy cho Gateway.

## Điều kiện tiên quyết

- Một **Amazon EKS cluster đã cài Envoy Gateway**, với phiên bản Kubernetes mà bản Envoy Gateway hỗ trợ.
- Các công cụ dòng lệnh `kubectl`, `helm`, `eksctl`, và AWS credential cho account của cluster.
- **Pod IP định tuyến được trong VPC**, ví dụ dùng Amazon VPC CNI.
- **Ít nhất 2 subnet ở các AZ khác nhau**, có tag **`kubernetes.io/role/elb=1`**. Controller dùng tag này để phát hiện subnet cho proxy **internet-facing** (loại mà hướng dẫn này tạo). Với proxy **internal**, tag subnet là **`kubernetes.io/role/internal-elb`**.
- Một **proxy role** có ARN dùng làm `roleArn`. Proxy dùng role này để đẩy log lên CloudWatch Logs và khi filter/extension của Envoy gọi dịch vụ AWS. Xem [Tạo proxy role](../02-set-up.md#tạo-proxy-role).

## Bước 1: Cấp quyền cho controller

Controller chạy trong pod Envoy Gateway và dùng ServiceAccount của pod đó. Tạo IAM policy cho controller từ file `iam-policy.json` trong [repository của project](https://github.com/aws/elb-envoy-remote-infra-provider), rồi gắn vào ServiceAccount đó bằng **IAM Roles for Service Accounts (IRSA)**.

Gắn policy vào ServiceAccount của Envoy Gateway:

```bash
eksctl create iamserviceaccount --cluster my-cluster \
  --namespace envoy-gateway-system --name envoy-gateway \
  --attach-policy-arn arn:aws:iam::<ACCOUNT_ID>:policy/ELBProxyControllerPolicy \
  --override-existing-serviceaccounts --approve
```

Thay `my-cluster` bằng tên cluster và `<ACCOUNT_ID>` bằng account ID.

## Bước 2: Cài controller

Cài controller bằng Helm vào namespace `envoy-gateway-system`.

1. Cài Helm chart:

   ```bash
   helm install elb-envoy-remote-infra-provider \
     oci://public.ecr.aws/aws-elb-proxy/elb-envoy-remote-infra-provider-chart \
     -n envoy-gateway-system \
     --set clusterName=my-cluster --set aws.region=us-east-1 --set aws.vpcId=<VPC_ID>
   ```

2. Đặt infrastructure provider của Envoy Gateway thành **`Remote`** để nó ủy thác việc tạo proxy cho controller, rồi **restart Envoy Gateway** để sidecar được inject:

   ```yaml
   provider:
     type: Custom
     custom:
       resource:
         type: Kubernetes
       infrastructure:
         type: Remote
         remote:
           service:
             unix:
               path: /var/run/elb-envoy-remote-infra-provider/server.sock
   ```

Thay `my-cluster`, Region và `<VPC_ID>` bằng giá trị của bạn.

> Ghi chú người dịch: trang gốc không ghi lệnh restart cụ thể (ví dụ `kubectl rollout restart deployment/envoy-gateway -n envoy-gateway-system`).

## Bước 3: Tạo EnvoyProxy và GatewayClass

GatewayClass thuộc về **Envoy Gateway**, không phải controller. Nó trỏ tới một EnvoyProxy **tắt access log** — vì access log mặc định của Envoy Gateway ghi ra **file sink**, mà proxy **từ chối** file sink, nên EnvoyProxy này đặt `telemetry.accessLog.disable: true`.

1. Lưu nội dung sau thành `gatewayclass.yaml`:

   ```yaml
   apiVersion: gateway.envoyproxy.io/v1alpha1
   kind: EnvoyProxy
   metadata:
     name: elb-proxy
     namespace: envoy-gateway-system
   spec:
     ipFamily: IPv4
     telemetry:
       accessLog:
         disable: true
   ---
   apiVersion: gateway.networking.k8s.io/v1
   kind: GatewayClass
   metadata:
     name: elb-proxy-aws
   spec:
     controllerName: gateway.envoyproxy.io/gatewayclass-controller
     parametersRef:
       group: gateway.envoyproxy.io
       kind: EnvoyProxy
       name: elb-proxy
       namespace: envoy-gateway-system
   ```

2. Apply file:

   ```bash
   kubectl apply -f gatewayclass.yaml
   ```

## Bước 4: Triển khai echo backend

Triển khai ứng dụng echo mẫu làm backend cho Gateway.

1. Lưu nội dung sau thành `echo.yaml`:

   ```yaml
   apiVersion: v1
   kind: Namespace
   metadata:
     name: echo
   ---
   apiVersion: apps/v1
   kind: Deployment
   metadata:
     name: echo
     namespace: echo
   spec:
     replicas: 1
     selector:
       matchLabels:
         app: echo
     template:
       metadata:
         labels:
           app: echo
       spec:
         containers:
         - name: echo
           image: registry.k8s.io/gateway-api/echo-basic:v1.5.1
           ports:
           - containerPort: 3000
   ---
   apiVersion: v1
   kind: Service
   metadata:
     name: echo
     namespace: echo
   spec:
     selector:
       app: echo
     ports:
     - name: http
       port: 8080
       targetPort: 3000
   ```

2. Apply file:

   ```bash
   kubectl apply -f echo.yaml
   ```

## Bước 5: Tạo Gateway và HTTPRoute

Tạo Gateway dùng GatewayClass ở Bước 3, và HTTPRoute gửi traffic tới echo backend.

1. Lưu nội dung sau thành `gateway.yaml`:

   ```yaml
   apiVersion: gateway.networking.k8s.io/v1
   kind: Gateway
   metadata:
     name: echo-gateway
     namespace: echo
   spec:
     gatewayClassName: elb-proxy-aws
     listeners:
     - name: http
       protocol: HTTP
       port: 80
       allowedRoutes:
         namespaces:
           from: Same
   ---
   apiVersion: gateway.networking.k8s.io/v1
   kind: HTTPRoute
   metadata:
     name: echo
     namespace: echo
   spec:
     parentRefs:
     - name: echo-gateway
     rules:
     - matches:
       - path:
           type: PathPrefix
           value: /
       backendRefs:
       - name: echo
         port: 8080
   ```

2. Apply file:

   ```bash
   kubectl apply -f gateway.yaml
   ```

> **Lưu ý:** Gateway **chưa có địa chỉ** ở bước này. Controller chỉ tạo proxy cho Gateway **có gắn ELBProxyConfiguration**.

## Bước 6: Gắn ELBProxyConfiguration

ELBProxyConfiguration báo controller tạo proxy cho Gateway. Tạo nó **cùng namespace với Gateway**. Không có ELBProxyConfiguration → Gateway **không có proxy**.

1. Lưu nội dung sau thành `proxy.yaml`. Ví dụ đặt `internet-facing` để bạn truy cập proxy từ máy mình. **Phải đặt `"off"` trong dấu nháy** để không bị đọc thành boolean.

   ```yaml
   apiVersion: gateway.elbproxy.aws/v1alpha1
   kind: ELBProxyConfiguration
   metadata:
     name: echo-proxy
     namespace: echo
   spec:
     targetRefs:
     - group: gateway.networking.k8s.io
       kind: Gateway
       name: echo-gateway
     roleArn: ${PROXY_ROLE_ARN}
     networkConfiguration:
       ipConfiguration:
         ipAddressingConfiguration:
           ipv4Addressability: internet-facing
           ipv6Addressability: "off"
   ```

2. Đặt role ARN rồi apply file (thay ARN mẫu bằng ARN proxy role của bạn):

   ```bash
   export PROXY_ROLE_ARN=arn:aws:iam::123456789012:role/my-proxy-role
   envsubst < proxy.yaml | kubectl apply -f -
   ```

## Bước 7: Chờ Gateway

Khởi tạo proxy mất **vài phút**. Chờ Gateway chuyển sang `Programmed`:

```bash
kubectl wait gateway/echo-gateway -n echo \
  --for=condition=Programmed --timeout=15m
```

## Bước 8: Gửi request

Địa chỉ của Gateway chính là **DNS name của proxy**. Lấy địa chỉ rồi gửi request:

```bash
export GATEWAY_HOST=$(kubectl get gateway echo-gateway -n echo \
  -o jsonpath='{.status.addresses[0].value}')
curl -i http://$GATEWAY_HOST/
```

Echo server trả về JSON có tên pod và namespace. DNS name có thể mất **vài phút** mới phân giải được sau khi proxy được tạo.

## Dọn dẹp

**Xóa Gateway trước**, để controller gỡ proxy và các security group nó đã tạo. Sau đó xóa phần còn lại:

```bash
kubectl delete -f gateway.yaml
kubectl delete -f proxy.yaml
kubectl delete -f echo.yaml
kubectl delete -f gatewayclass.yaml
```

Hướng dẫn cài đặt đầy đủ, tài liệu cấu hình và bảng tương thích các phiên bản Envoy Gateway, Gateway API, Kubernetes được hỗ trợ: xem [project elb-envoy-remote-infra-provider trên GitHub](https://github.com/aws/elb-envoy-remote-infra-provider).
