# The base image of the app: the Java runtime of the app with Google Chrome, which the browser agent drives with Playwright.
# docker/base/build.sh builds it in CI each month, so Chrome stays up to date, and Jib puts the app on top of it.
FROM eclipse-temurin:25-jre

ARG DEBIAN_FRONTEND=noninteractive
RUN apt-get update \
    && apt-get install -y --no-install-recommends ca-certificates wget fonts-liberation \
    && wget -q -O /tmp/google-chrome.deb https://dl.google.com/linux/direct/google-chrome-stable_current_amd64.deb \
    && apt-get install -y --no-install-recommends /tmp/google-chrome.deb \
    && rm -rf /tmp/google-chrome.deb /var/lib/apt/lists/* \
    && google-chrome --version
