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
            ssh -i $KEY -o StrictHostKeyChecking=accept-new ec2-user@$APP_IP "
              sudo docker network create donor-net || true
              sudo docker rm -f backend frontend || true
              sudo docker run -d --name backend --network donor-net -p 8081:8081 -v donors:/data --restart always $U/donor-backend:$BUILD_NUMBER &&
              sudo docker run -d --name frontend --network donor-net -p 8080:8080 -e BACKEND_URL=http://backend:8081 --restart always $U/donor-frontend:$BUILD_NUMBER
            "
          '''
        }
      }
    }
  }
}
