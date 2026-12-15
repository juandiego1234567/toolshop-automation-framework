pipeline {
    agent {
        label 'pruebas'
    }

    tools {
        maven 'maven'
    }

    options {
        disableConcurrentBuilds()
        timeout(time: 10, unit: 'MINUTES')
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
                git branch: 'master',
                    url: 'https://github.com/juandiego1234567/toolshop-automation-framework.git'

                sh 'ls -l pom.xml'
            }
        }

        stage('Compilar pruebas') {
            steps {
                sh 'mvn -B clean test-compile'
            }
        }

        stage('Ejecutar login en tres navegadores') {
            steps {
                withCredentials([
                    file(
                        credentialsId: 'toolshop-config',
                        variable: 'CONFIG_PRUEBAS'
                    )
                ]) {
                    sh '''
                        set +x
                        set -eu

                        cp "$CONFIG_PRUEBAS" src/test/resources/config.properties
                        chmod 600 src/test/resources/config.properties

                        mvn -B test \
                            -Dtestng.suite=testng-grid.xml \
                            -Dejecucion.remota=true \
                            -Dgrid.url=http://selenium-hub:4444 \
                            -Dnavegador.headless=true
                    '''
                }
            }
        }
    }

    post {
        always {
            sh '''
                set +x
                set -eu

                rm -f src/test/resources/config.properties
                rm -f target/test-classes/config.properties
            '''

            allure(
                commandline: 'allure',
                includeProperties: false,
                reportBuildPolicy: 'ALWAYS',
                results: [
                    [path: 'target/allure-results']
                ]
            )
        }
    }
}