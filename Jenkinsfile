pipeline {
    agent any
    tools { jdk 'jdk21'; maven 'maven' }
    options { timestamps(); disableConcurrentBuilds() }
    stages {
        stage('Checkout') {
            steps { checkout scm }
        }
        stage('Build and test') {
            steps { bat 'mvn -B clean verify' }
        }
        stage('Build Docker image') {
            steps { bat 'docker compose build tp30-app' }
        }
        stage('Deploy') {
            steps { bat 'docker compose up -d --force-recreate tp30-app' }
        }
        stage('Smoke test') {
            steps {
                powershell '''
                    $ErrorActionPreference = 'Stop'
                    $response = Invoke-RestMethod -Uri 'http://127.0.0.1:8585/' -TimeoutSec 30
                    if ($response.service -ne 'TP30 CI/CD demo') { throw "Unexpected service response: $($response | ConvertTo-Json -Compress)" }
                    Invoke-RestMethod -Uri 'http://127.0.0.1:8585/actuator/health' -TimeoutSec 10 | ConvertTo-Json -Compress
                '''
            }
        }
    }
    post {
        always { junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml' }
    }
}
