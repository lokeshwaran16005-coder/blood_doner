pipeline {
  agent any
  parameters { string(name: 'APP_IP', defaultValue: '', description: 'Private IP of app server') }
  triggers { githubPush() }
  stages {
    stage('Checkout') {
      steps { checkout scm }
    }
    stage('Maven Build') {
      steps { dir('doner') { sh 'mvn -B clean package' } }
    }
    stage('Docker Build and Push') {
      steps {
        withCredentials([usernamePassword(credentialsId: 'dockerhub', usernameVariable: 'U', passwordVariable: 'P')]) {
          sh '''
            cd doner
            echo "$P" | docker login -u "$U" --password-stdin
            for m in backend frontend; do
              docker build --build-arg MODULE=$m -t $U/donor-$m:$BUILD_NUMBER .
              docker push $U/donor-$m:$BUILD_NUMBER
            done
          '''
        }
      }
    }
    stage('Deploy') {
      steps {
        withCredentials([usernamePassword(credentialsId: 'dockerhub', usernameVariable: 'U', passwordVariable: 'P'),
                         sshUserPrivateKey(credentialsId: 'app-ssh', keyFileVariable: 'KEY')]) {
          sh '''
            cd doner
            OPT="-i $KEY -o StrictHostKeyChecking=accept-new"
            scp $OPT deploy/docker-compose.yml ubuntu@$APP_IP:
            ssh $OPT ubuntu@$APP_IP "DOCKER_USER=$U TAG=$BUILD_NUMBER sudo -E docker compose up -d"
          '''
        }
      }
    }
  }
}
