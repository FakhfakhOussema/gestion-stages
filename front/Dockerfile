FROM httpd:2.4
# Adresse du serveur back, modifiable dans docker-compose.yml
ENV BACKEND_URL=http://back:8080
COPY front.conf conf/extra/front.conf
RUN echo "Include conf/extra/front.conf" >> conf/httpd.conf
# Remplacer la page d'exemple d'Apache par nos pages
RUN rm -f htdocs/index.html
COPY public htdocs
EXPOSE 80
