echo "### Starting test environment..."
docker compose up -d
sleep 5s
echo "### Inserting authorizers.xml into Apache NiFi Container..."
docker cp ./opa/authorizers.xml tests-nifi-1:/opt/nifi/nifi-current/conf/authorizers.xml
echo "### Inserting login-identity-providers.xml into Apache NiFi Container..."
docker cp ../login-identity-providers.xml tests-nifi-1:/opt/nifi/nifi-current/conf/login-identity-providers.xml
echo "### Restarting Apache NiFi Container to activate new authorizers.xml..."
docker restart tests-nifi-1
echo "### Finished setting up test environment."