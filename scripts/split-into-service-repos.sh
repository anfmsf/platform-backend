#!/usr/bin/env bash

set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
SOURCE_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
TARGET_ROOT="${1:-$SOURCE_ROOT/../platform-backend-split}"

JAVA_VERSION="21"
SPRING_BOOT_VERSION="3.2.5"
SPRING_CLOUD_VERSION="2023.0.1"
MAPSTRUCT_VERSION="1.5.5.Final"
LOMBOK_MAPSTRUCT_BINDING_VERSION="0.2.0"
JJWT_VERSION="0.12.5"

SERVICES=(
  common-library
  api-gateway
  service-discovery
  config-server
  auth-service
  user-service
  provider-service
  catalog-service
  booking-service
  payment-service
  review-service
  notification-service
)

echo "Source monorepo: $SOURCE_ROOT"
echo "Target split root: $TARGET_ROOT"
echo

mkdir -p "$TARGET_ROOT"

generate_root_pom() {
  local service="$1"
  local repo_artifact="platform-${service}"
  cat > "$2" <<EOF
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>${SPRING_BOOT_VERSION}</version>
        <relativePath/>
    </parent>

    <groupId>com.marketplace.platform</groupId>
    <artifactId>${repo_artifact}</artifactId>
    <version>1.0.0-SNAPSHOT</version>
    <packaging>pom</packaging>
    <name>${repo_artifact}</name>

    <properties>
        <java.version>${JAVA_VERSION}</java.version>
        <spring-cloud.version>${SPRING_CLOUD_VERSION}</spring-cloud.version>
        <mapstruct.version>${MAPSTRUCT_VERSION}</mapstruct.version>
        <lombok-mapstruct-binding.version>${LOMBOK_MAPSTRUCT_BINDING_VERSION}</lombok-mapstruct-binding.version>
        <jjwt.version>${JJWT_VERSION}</jjwt.version>
    </properties>

    <modules>
        <module>${service}</module>
    </modules>

    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>org.springframework.cloud</groupId>
                <artifactId>spring-cloud-dependencies</artifactId>
                <version>\${spring-cloud.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
            <dependency>
                <groupId>org.mapstruct</groupId>
                <artifactId>mapstruct</artifactId>
                <version>\${mapstruct.version}</version>
            </dependency>
            <dependency>
                <groupId>io.jsonwebtoken</groupId>
                <artifactId>jjwt-api</artifactId>
                <version>\${jjwt.version}</version>
            </dependency>
            <dependency>
                <groupId>io.jsonwebtoken</groupId>
                <artifactId>jjwt-impl</artifactId>
                <version>\${jjwt.version}</version>
            </dependency>
            <dependency>
                <groupId>io.jsonwebtoken</groupId>
                <artifactId>jjwt-jackson</artifactId>
                <version>\${jjwt.version}</version>
            </dependency>
            <dependency>
                <groupId>com.marketplace.platform</groupId>
                <artifactId>common-library</artifactId>
                <version>1.0.0-SNAPSHOT</version>
            </dependency>
        </dependencies>
    </dependencyManagement>

    <build>
        <pluginManagement>
            <plugins>
                <plugin>
                    <groupId>org.apache.maven.plugins</groupId>
                    <artifactId>maven-compiler-plugin</artifactId>
                    <configuration>
                        <source>\${java.version}</source>
                        <target>\${java.version}</target>
                        <annotationProcessorPaths>
                            <path>
                                <groupId>org.projectlombok</groupId>
                                <artifactId>lombok</artifactId>
                                <version>\${lombok.version}</version>
                            </path>
                            <path>
                                <groupId>org.mapstruct</groupId>
                                <artifactId>mapstruct-processor</artifactId>
                                <version>\${mapstruct.version}</version>
                            </path>
                            <path>
                                <groupId>org.projectlombok</groupId>
                                <artifactId>lombok-mapstruct-binding</artifactId>
                                <version>\${lombok-mapstruct-binding.version}</version>
                            </path>
                        </annotationProcessorPaths>
                    </configuration>
                </plugin>
            </plugins>
        </pluginManagement>
    </build>
</project>
EOF
}

for service in "${SERVICES[@]}"; do
  service_src="$SOURCE_ROOT/$service"
  repo_dir="$TARGET_ROOT/$service"

  if [[ ! -d "$service_src" ]]; then
    echo "Skipping $service (missing source directory)"
    continue
  fi

  echo "Creating split repo for: $service"
  rm -rf "$repo_dir"
  mkdir -p "$repo_dir"

  cp -R "$service_src" "$repo_dir/"
  cp "$SOURCE_ROOT/.gitignore" "$repo_dir/.gitignore"
  generate_root_pom "$service" "$repo_dir/pom.xml"

  cat > "$repo_dir/README.md" <<EOF
# ${service}

This repository was split from the \`platform-backend\` monorepo.

## Build

\`\`\`bash
mvn -DskipTests clean package
\`\`\`

## Run

\`\`\`bash
mvn -pl ${service} spring-boot:run
\`\`\`

## Notes

- This module still depends on shared artifact \`com.marketplace.platform:common-library:1.0.0-SNAPSHOT\` (except \`common-library\` itself).
- Publish/install \`common-library\` before running dependent services.
EOF

  (
    cd "$repo_dir"
    git init -q
    git add .
    git commit -q -m "Initial split from monorepo"
  )
done

echo
echo "Done. Split repositories created under: $TARGET_ROOT"
echo "Each service directory is now an independent git repository."
