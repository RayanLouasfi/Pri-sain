// Pipeline PRI-SAIN V2 (job Multibranch Pipeline)
//  - Staging (automatique) : vérification horaire du dépôt, build + tests front et back,
//    déploiement staging uniquement sur la branche main.
//  - Production (manuelle) : build d'un tag lancé à la main, validation, déploiement prod.
//
// Prérequis sur l'agent Jenkins : JDK 25, Node.js + npm, ssh/scp.
// Credential Jenkins "prisain-deploy" (SSH Username with private key) autorisé sur
// les VM back et proxy de staging ET de production.

def deployer(String cible, String apiHost, String proxyHost, String port) {
    withCredentials([sshUserPrivateKey(credentialsId: 'prisain-deploy',
                                       keyFileVariable: 'CLE_SSH',
                                       usernameVariable: 'UTILISATEUR_SSH')]) {
        def ssh = 'ssh -i "$CLE_SSH" -o StrictHostKeyChecking=accept-new'
        def scp = 'scp -i "$CLE_SSH" -o StrictHostKeyChecking=accept-new'
        sh """
            # Back : copie du jar puis redémarrage du service de l'environnement
            ${scp} back/target/prisain-back.jar \$UTILISATEUR_SSH@${apiHost}:/opt/prisain/${cible}/prisain-back.jar
            ${ssh} \$UTILISATEUR_SSH@${apiHost} 'sudo systemctl restart prisain-back-${cible}'

            # Front : remplacement des fichiers statiques servis par le reverse proxy
            ${ssh} \$UTILISATEUR_SSH@${proxyHost} 'rm -rf /var/www/prisain-${cible}/*'
            ${scp} -r front/dist/* \$UTILISATEUR_SSH@${proxyHost}:/var/www/prisain-${cible}/

            # Vérification : le back répond
            for i in \$(seq 1 30); do
              curl -fs --connect-timeout 3 --max-time 5 http://${apiHost}:${port}/api/sante && exit 0
              sleep 2
            done
            echo 'Le back ne répond pas après déploiement' && exit 1
        """
    }
}

// Migrations Flyway (ADR-003) : appliquées par Jenkins avec le compte migration_user_<env> (DDL),
// avant le déploiement. Le back tourne ensuite avec app_user_<env> (données uniquement).
// Credentials Jenkins requis pour chaque environnement (staging, prod) :
//   - "prisain-db-url-<env>"       (Secret text) : jdbc:postgresql://<prisain-db>:5432/prisain_<env>
//   - "prisain-db-migration-<env>" (Username with password) : migration_user_<env> et son mot de passe
def migrer(String cible) {
    withCredentials([
        string(credentialsId: "prisain-db-url-${cible}", variable: 'FLYWAY_URL'),
        usernamePassword(credentialsId: "prisain-db-migration-${cible}",
                         usernameVariable: 'FLYWAY_USER', passwordVariable: 'FLYWAY_PASSWORD')
    ]) {
        dir('back') {
            sh './mvnw -B flyway:migrate'
        }
    }
}

pipeline {
    agent any

    triggers {
        // Toutes les heures ; ne lance un build que s'il y a eu un changement.
        pollSCM('H * * * *')
    }

    options {
        disableConcurrentBuilds()
    }

    environment {
        // Adresses sur le réseau CI/CD ; chaque environnement a ses propres VM.
        BACK_STAGING  = '10.0.0.2'    // prisain-staging-back
        PROXY_STAGING = '10.0.0.1'    // prisain-staging-proxy
        PORT_STAGING  = '8081'
        BACK_PROD     = '10.0.0.12'   // prisain-prod-back
        PROXY_PROD    = '10.0.0.11'   // prisain-prod-proxy
        PORT_PROD     = '8082'
    }

    stages {
        stage('Back : build et tests') {
            steps {
                dir('back') {
                    sh './mvnw -B verify'
                }
            }
            post {
                always { junit allowEmptyResults: true, testResults: 'back/target/surefire-reports/*.xml' }
            }
        }

        stage('Front : lint, tests, build') {
            steps {
                dir('front') {
                    sh 'npm ci'
                    sh 'npm run lint'
                    sh 'npm test'
                    sh 'npm run build'
                }
            }
        }

        stage('Migrations staging') {
            when { branch 'main' }
            steps {
                script { migrer('staging') }
            }
        }

        stage('Déploiement staging') {
            when { branch 'main' }
            steps {
                script { deployer('staging', env.BACK_STAGING, env.PROXY_STAGING, env.PORT_STAGING) }
            }
        }

        stage('Déploiement production') {
            when { buildingTag() }
            steps {
                input message: "Déployer la version ${env.TAG_NAME} en production ?", ok: 'Déployer'
                script {
                    migrer('prod')
                    deployer('prod', env.BACK_PROD, env.PROXY_PROD, env.PORT_PROD)
                }
            }
        }
    }

    post {
        success { archiveArtifacts artifacts: 'back/target/prisain-back.jar, front/dist/**', fingerprint: true }
    }
}
