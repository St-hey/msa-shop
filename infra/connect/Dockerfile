FROM confluentinc/cp-kafka-connect:8.4.1

RUN confluent-hub install --no-prompt confluentinc/kafka-connect-jdbc:10.9.10

ADD --chmod=644 https://repo1.maven.org/maven2/org/mariadb/jdbc/mariadb-java-client/3.5.11/mariadb-java-client-3.5.11.jar \
    /usr/share/confluent-hub-components/confluentinc-kafka-connect-jdbc/lib/
