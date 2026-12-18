FROM eclipse-temurin:17-jdk
WORKDIR /app
COPY . .
RUN javac *.java
EXPOSE 10000
CMD ["sh","-c","java FoodShareServer"]
