/* localStorage is per origin, so localhost:5500 and 127.0.0.1:5500 do not share movie_user / movie_token.
   Always use 127.0.0.1: if a page is opened through localhost, switch to the same URL on 127.0.0.1. */
(function () {
  if (location.hostname === 'localhost') {
    location.replace(location.href.replace('//localhost', '//127.0.0.1'));
  }
})();
