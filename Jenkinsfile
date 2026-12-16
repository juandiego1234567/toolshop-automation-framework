pipeline {
    // Ejecuta el trabajo en el agente que tiene la etiqueta "pruebas".
    agent {
        label 'pruebas'
    }

    // Usa la instalación de Maven llamada "maven" en Jenkins.
    tools {
        maven 'maven'
    }

    options {
        // Evita ejecutar dos builds de esta tarea al mismo tiempo.
        disableConcurrentBuilds()

        // Detiene el pipeline si supera los diez minutos.
        timeout(time: 10, unit: 'MINUTES')
    }

    stages {
        stage('Comprobar herramientas') {
            steps {
                // Muestra las versiones para comprobar el entorno del agente.
                sh 'java -version'
                sh 'git --version'
                sh 'mvn -version'
            }
        }

        stage('Descargar proyecto') {
            steps {
                // Descarga el código de la rama master de GitHub.
                git branch: 'master',
                    url: 'https://github.com/juandiego1234567/toolshop-automation-framework.git'

                // Comprueba que el archivo de Maven está en el agente.
                sh 'ls -l pom.xml'
            }
        }

        stage('Compilar pruebas') {
            steps {
                // Borra los resultados anteriores y compila sin ejecutar tests.
                sh 'mvn -B clean test-compile'
            }
        }

        stage('Ejecutar login en tres navegadores') {
            steps {
                // Obtiene el archivo privado guardado en Jenkins.
                withCredentials([
                    file(
                        credentialsId: 'toolshop-config',
                        variable: 'CONFIG_PRUEBAS'
                    )
                ]) {
                    sh '''
                        # No muestra los comandos que manipulan el archivo privado.
                        set +x

                        # Detiene este bloque si un comando falla
                        # o se utiliza una variable que no existe.
                        set -eu

                        # Coloca la configuración donde la aplicación la busca.
                        cp "$CONFIG_PRUEBAS" src/test/resources/config.properties

                        # Solo el propietario puede leer y modificar esta copia.
                        chmod 600 src/test/resources/config.properties

                        # Ejecuta la suite de Chrome, Edge y Firefox en Grid.
                        # El XML decide si se ejecutan por turnos o en paralelo.
                        # Headless permite ejecutar sin una ventana visible.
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
        // Ejecuta estas acciones aunque alguna prueba haya fallado.
        always {
            // Retira las copias de la configuración privada del proyecto.
            sh '''
                set +x
                set -eu

                rm -f src/test/resources/config.properties
                rm -f target/test-classes/config.properties
            '''

            // Publica el resumen de pruebas y su historial en Jenkins.
            // Lee los XML de Maven; no cambia las pruebas de TestNG a JUnit.
            junit(
                testResults: 'target/surefire-reports/TEST-*.xml',
                allowEmptyResults: false
            )

            // Publica el reporte visual con los pasos y las capturas en allure.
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