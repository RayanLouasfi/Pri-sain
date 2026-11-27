// Pipeline PRI-SAIN V2 (job Multibranch Pipeline)
//  - Staging (automatique) : vérification horaire du dépôt, build + tests front et back,
//    déploiement staging uniquement sur la branche main.
//  - Production (manuelle) : build d'un tag lancé à la main, validation, déploiement prod.
//
// Prérequis sur l'agent Jenkins : JDK 25, Node.js + npm, ssh/scp.
// Credential Jenkins "prisain-deploy" (SSH Username with private key) autorisé sur
// prisain-api et prisain-proxy.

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
              curl -fs http://${apiHost}:${port}/api/sante && exit 0
              sleep 2
            done
            echo 'Le back ne répond pas après déploiement' && exit 1
        """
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
        API_HOST     = '10.0.0.2'   // prisain-api, réseau CI/CD
        PROXY_HOST   = '10.0.0.1'   // prisain-proxy, réseau CI/CD
        PORT_STAGING = '8081'
        PORT_PROD    = '8082'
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

        stage('Déploiement staging') {
            when { branch 'main' }
            steps {
                script { deployer('staging', env.API_HOST, env.PROXY_HOST, env.PORT_STAGING) }
            }
        }

        stage('Déploiement production') {
            when { buildingTag() }
            steps {
                input message: "Déployer la version ${env.TAG_NAME} en production ?", ok: 'Déployer'
                script { deployer('prod', env.API_HOST, env.PROXY_HOST, env.PORT_PROD) }
            }
        }
    }

    post {
        success { archiveArtifacts artifacts: 'back/target/prisain-back.jar, front/dist/**', fingerprint: true }
    }
}
