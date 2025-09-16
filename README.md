Hello Kotlin AgentCore
----------------------

Run Locally:

1. Auth
1. Enable Model Access in `us-west-2` to Amazon Nova Lite

```
./gradlew run
```

Containerize and Run Locally:

```
pack build --builder heroku/builder:24 hello-kotlin-agentcore
docker run -it -p8080:8080 -eAWS_ACCESS_KEY_ID=$AWS_ACCESS_KEY_ID -eAWS_SECRET_ACCESS_KEY=$AWS_SECRET_ACCESS_KEY hello-kotlin-agentcore
```

Deploy on AgentCore:

```
export AWS_REGION=us-west-2
npx aws-cdk bootstrap
npx aws-cdk deploy
```
