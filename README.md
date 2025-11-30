<h1 align="center"> Multi User Identity Provider for Apache NiFi</h1> <br>

## Introduction
This plugin contains a login provider that allows authentication against a file which contains username together with a SHA265 encrypted password. Further it does not contain a GroupProvider Feature, meaning it can not be used for authorization.

The plugin is intended to be used in conjunction with other plugins that completely outsource authorization and user management (e.g., OPA, where users and their permissions are stored in Rego files. This setup is also used in the /test folder in this Repo).

## Features
* Adds a Login Identity Provider which authenticates logins of users from a file containing username and SHA265(HEX) encrypted passsword
* Practical for using OPA authorization in NIFI if no other software such as LDAP is to be used (e.g. for testing purposes).


## Requirements

### Plugin
For building the plugin in ``/provider``.

* [Java 11 JDK](https://www.oracle.com/java/technologies/javase/jdk11-archive-downloads.html) (NiFi 1.x) or [Java 21 JDK](https://www.oracle.com/java/technologies/javase/jdk21-archive-downloads.html) (NiFi 2.x)
* [Maven](https://maven.apache.org/download.cgi)


### Docker
For using the test environment in ``/tests``.

* [Docker](https://www.docker.com/get-docker)


## Quick Start

### Building the plugin
To build the plugin go into the ``/provider`` folder and execute:
````mvn package````.
This builds the ``.nar``-plugin in the ``/target`` folder for the latest NiFi version. To target a specific version of NiFi use the corresponding maven profile.
````bash
mvn package
````

### Using the plugin

In order to use the plugin in Apache NiFi the following steps must be performed:
1. Add the following snippet to your ``login-identity-providers.xml`` in the NiFi path /opt/nifi/nifi-current/conf/.
````xml
<!-- example snippet -->
<provider>
    <identifier>multi-user-file-provider</identifier>
    <class>sjung.MultiUserFileProvider</class>
    <property name="Users Identity File">./conf/users-ident.xml</property>
    <property name="Authentication Expiration Ms">3600000</property> <!-- Standard: 1 hour-->
</provider>
````
You 
2. Add the file defined in the ``Users Identity File`` property that contains the username and hashed passwords (e.g. the ``users-ident.xml``).
3. Set the propertie in the nifi.properties file: ``nifi.security.user.login.identity.provider=multi-user-file-provider`` or use the ``NIFI_SECURITY_USER_LOGIN_IDENTITY_PROVIDER`` env.
4. With ``NIFI_LOGIN_IDENTITY_PROVIDER_CONFIGURATION_FILE: "./conf/replaced-login-identity-providers.xml"`` you can then finally set the path to the new login-identity-provider.xml (e.g. "replaced-login-identity-providers.xml").
5. If NiFi for some reason dont take the envs you set, you can also enter the properties into the ``nifi.properites`` file and restart NiFi.

You can look into the /tests for a functional example using the provider in combination with a small opa setup.

### Properties
The following properties can be configurated in the ``login-identity-providers.xml`` or using the environment variables:

| Property Key | Type | Default | Description |
| --- | --- | --- | --- |
| `Users Identity File` | String | `./conf/users-ident.xml` | The file where the usernames and SHA265(HEX) encrypted passwords are contained. **required** |
| `Authentication Expiration Ms` | Number | `3600000` | The time in Milisecons where a logged in user is authenticated till expiration. **required** |

## Testing
In order to test the provider you can go to the /test folder and user ``docker compose up`` to start the test-system.