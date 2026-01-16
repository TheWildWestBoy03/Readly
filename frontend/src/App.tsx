import './App.css'
import { BrowserRouter, Route, Routes } from 'react-router-dom'
import Header from './components/header/templates/Header';
import ProfilePage from './components/profile-page/ProfilePage';
import BooksPage from './components/books-page/templates/BooksPage';
import WelcomePage from './components/welcome-page/templates/WelcomePage';
import { ReactKeycloakProvider, useKeycloak } from '@react-keycloak/web';
import keycloak from './components/Keycloak';
import { useEffect } from 'react';
import axios from 'axios';
import BookPage from './components/book-page/templates/BookPage';
import AddBookPage from './components/add-book-page/templates/AddBookPage';

const initOptions = {
  onLoad: 'check-sso',
  redirectUri: window.location.origin + window.location.pathname
}

function App() {
  return (
    <>
      <ReactKeycloakProvider authClient={keycloak} initOptions={initOptions}>
        <BrowserRouter>
          <Routes>
            <Route element={<Header />}>
              <Route index path='/' element={<WelcomePage />} />
              <Route path='/dashboard' element={<ProfilePage />} />
              <Route path='/book/:bookName' element={<BookPage />} />
              <Route path='/books' element={<BooksPage />} />
              <Route path='/add-new-book' element={<AddBookPage />} />
            </Route>
          </Routes>      
        </BrowserRouter>
        <SecuredContent />
      </ReactKeycloakProvider>
    </>
  )
}

const SecuredContent = () => {
  const { keycloak} = useKeycloak();
  const isLoggedIn = keycloak.authenticated;

  useEffect(() => {
    async function syncUserWithDb() {
      try {
        const usersave_url = "http://localhost:8081/api/v1/auth/save-user";
        console.log(keycloak.token);
        const config = {
            headers: { Authorization: `Bearer ${keycloak.token}` }
        };

        const result = await axios.get(usersave_url, config);
        console.log(result.data);
        console.log("User synchronized successfully");
      } catch (err) {
          console.error("Failed to sync user with backend", err);
      }
    }

    syncUserWithDb();
  }, [isLoggedIn])

  return "";
}

export default App
