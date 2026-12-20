pipeline {
    // El trabajador ejecuta los comandos; el Controller solo coordina.
    agent {
        label 'pruebas'
    }

    tools {
        maven 'maven'
    }

    options {
        disableConcurrentBuilds()
        timeout(time: 10, unit: 'MINUTES')

        // Descargamos el proyecto en nuestra etapa, no dos veces.
        skipDefaultCheckout()

        // Conserva las ultimas 20 ejecuciones y sus reportes.
        buildDiscarder(logRotator(numToKeepStr: '20'))
    }

    triggers {
        // Jenkins corre en Docker local, sin una URL publica accesible desde GitHub.
        // Por eso consulta el repositorio en lugar de recibir un webhook.
        // Revisa cada cinco minutos; solo ejecuta pruebas si detecta cambios.
        pollSCM('H/5 * * * *')
    }

    stages {
        stage('Comprobar herramientas') {
            steps {
                sh 'java -version'
                sh 'git --version'
                sh 'mvn -version'
            }
        }

        stage('Descargar proyecto') {
            steps {
                // Usa el repositorio y la revision asociados al Jenkinsfile.
                checkout scm
                sh 'ls -l pom.xml'
            }
        }

        stage('Compilar pruebas') {
            steps {
                // Borra los resultados anteriores y compila sin ejecutar tests.
                sh 'mvn -B clean test-compile'
            }
        }

        stage('Comprobar Grid') {
            steps {
                // Espera brevemente si Grid todavia esta arrancando.
                // No reinicia contenedores ni repite pruebas fallidas.
                sh '''
                    set -eu

                    for intento in 1 2 3 4 5 6 7 8 9 10; do
                        if curl --fail --silent --show-error \
                            --connect-timeout 3 --max-time 5 \
                            http://selenium-hub:4444/status \
                            | grep -Eq '"ready"[[:space:]]*:[[:space:]]*true'; then
                            echo "Selenium Grid esta listo."
                            exit 0
                        fi

                        echo "Grid no esta listo. Comprobacion $intento de 10."
                        sleep 2
                    done

                    echo "ERROR: Grid no respondio como listo. Revisa el Hub y los nodos."
                    exit 1
                '''
            }
        }

        stage('Ejecutar pruebas en Selenium Grid') {
            steps {
                sh '''
                    set -eu

                    # El XML decide el orden y el paralelismo de los navegadores.
                    mvn -B test \
                        -Dtestng.suite=testng-grid.xml \
                        -Dejecucion.remota=true \
                        -Dgrid.url=http://selenium-hub:4444 \
                        -Dnavegador.headless=true
                '''
            }
        }
    }

    post {
        always {
            // Si fallamos antes de los tests, no hay resultados nuevos que publicar.
            script {
                if (fileExists('target/surefire-reports')) {
                    junit(
                        testResults: 'target/surefire-reports/TEST-*.xml',
                        allowEmptyResults: false
                    )
                } else {
                    echo 'No hay resultados de Maven: revisa la etapa que fallo.'
                }

                if (fileExists('target/allure-results')) {
                    allure(
                        commandline: 'allure',
                        includeProperties: false,
                        reportBuildPolicy: 'ALWAYS',
                        results: [
                            [path: 'target/allure-results']
                        ]
                    )
                } else {
                    echo 'No hay resultados de Allure para esta ejecucion.'
                }
            }
        }
    }
}
