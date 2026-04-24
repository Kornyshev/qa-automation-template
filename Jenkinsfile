// =============================================================================
// Jenkins declarative pipeline для qa-automation-template.
//
// Рассчитан на Jenkins с:
//  - глобально сконфигурированными tool installations JDK 21 и Maven 3.9
//    (Manage Jenkins → Tools). Имена 'jdk-21' и 'maven-3.9' ниже нужно
//    подменить на реальные имена в вашем Jenkins, если они отличаются.
//  - установленным плагином Allure Jenkins Plugin (Manage Jenkins → Plugins).
//  - Credential'ом с ID 'reqres-api-key' типа "Secret text" (Manage Jenkins →
//    Credentials → System → Global → Add Credentials).
// =============================================================================

pipeline {
    agent any

    tools {
        // Имена должны совпадать с заданными в Manage Jenkins → Tools.
        jdk 'jdk-21'
        maven 'maven-3.9'
    }

    parameters {
        // Позволяет вручную выбрать окружение при запуске пайплайна. По умолчанию — ci.
        choice(
            name: 'ENV',
            choices: ['ci', 'dev'],
            description: 'Окружение, которое читает Owner (-Denv=<ENV>)'
        )
    }

    environment {
        // credentials() привязывает Jenkins Credential к переменной окружения.
        // Jenkins сам маскирует значение в логах — даже echo $REQRES_API_KEY
        // выведет **** в консоли сборки. Это правильный способ работы с
        // секретами — не хранить их в коде, pipeline-файле или параметрах.
        REQRES_API_KEY = credentials('reqres-api-key')

        MAVEN_OPTS = '-Dstyle.color=always'
    }

    options {
        timestamps()
        buildDiscarder(logRotator(numToKeepStr: '20', artifactNumToKeepStr: '10'))
        timeout(time: 30, unit: 'MINUTES')
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Build') {
            steps {
                sh 'mvn -B -ntp clean compile test-compile'
            }
        }

        stage('Test') {
            steps {
                // -Denv пробрасывает выбранное окружение в Owner.
                // Surefire JVM унаследует REQRES_API_KEY из environment.
                sh "mvn -B -ntp test -Denv=${params.ENV}"
            }
        }

        stage('Allure Report') {
            steps {
                // Генерация статического HTML-отчёта через allure-maven plugin.
                // Папка target/site/allure-maven-plugin/ затем архивируется как
                // build artifact и параллельно публикуется Allure Jenkins plugin'ом
                // в post-блоке — эти два пути дополняют друг друга.
                sh 'mvn -B -ntp allure:report'
            }
        }

        stage('Archive') {
            steps {
                archiveArtifacts artifacts: 'target/site/allure-maven-plugin/**',
                                 allowEmptyArchive: true,
                                 fingerprint: false
            }
        }
    }

    post {
        always {
            // JUnit-отчёт: Jenkins покажет тренд прохождения на странице job'а.
            junit testResults: 'target/surefire-reports/TEST-*.xml',
                  allowEmptyResults: true

            // Allure Jenkins plugin: в отличие от archive-artifacts он встраивает
            // отчёт в UI самого Jenkins, ведёт историю прогонов и показывает
            // стабильность/нестабильность тестов между сборками.
            // Если плагин не установлен — этот шаг упадёт с понятной ошибкой
            // "No such DSL method 'allure' found".
            allure includeProperties: false,
                   jdk: '',
                   results: [[path: 'target/allure-results']]
        }
    }
}
