pipeline {
    /* Конвейер выполняется на Windows Agent с меткой из методички */
    agent {
        label 'windows-java25-agent'
    }

    options {
        timestamps()
        disableConcurrentBuilds()
        buildDiscarder(logRotator(numToKeepStr: '20'))
    }

    stages {
        stage('Checkout') {
            steps {
                echo 'Получение исходного кода из Git'
                checkout scm
            }
        }

        stage('Toolchain') {
            steps {
                echo 'Проверка Java'
                bat 'java -version'
                echo 'Проверка Maven'
                bat 'mvn -version'
                echo 'Проверка Git'
                bat 'git --version'
            }
        }

        stage('Build and Verify') {
            steps {
                echo 'Запуск полной проверки проекта (включая JaCoCo Check)'
                // Здесь выполнится сборка, тесты и проверка покрытия (упадет, если <80%)
                bat 'mvn -B -ntp clean verify'
            }
        }
    }

    post {
        always {
            echo 'Публикация XML-отчетов тестирования'
            junit(
                allowEmptyResults: true,
                testResults: 'target/surefire-reports/TEST-*.xml,target/failsafe-reports/TEST-*.xml'
            )

            echo 'Архивирование отчетов (включая HTML-отчет JaCoCo)'
            archiveArtifacts(
                artifacts: 'target/surefire-reports/**,target/failsafe-reports/**,target/site/jacoco/**',
                allowEmptyArchive: true
            )
        }
        success {
            echo 'Pipeline выполнен успешно! Покрытие кода соответствует норме.'
            // Архивируем JAR только при успешной сборке
            archiveArtifacts(
                artifacts: 'target/task-manager-cicd-1.0.0.jar',
                fingerprint: true
            )
        }
        failure {
            echo 'Pipeline завершился с ошибкой.'
            echo 'Возможно, не пройдены тесты или покрытие кода упало ниже 80%.'
        }
        unstable {
            echo 'Pipeline имеет статус UNSTABLE. Проверьте результаты тестирования.'
        }
    }
}