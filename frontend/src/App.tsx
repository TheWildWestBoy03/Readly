import './App.css'
import { BrowserRouter, Route, Routes } from 'react-router-dom'
import Header from './components/header/templates/Header';
import ProfilePage from './components/profile-page/ProfilePage';
import BooksPage from './components/books-page/templates/BooksPage';
import WelcomePage from './components/welcome-page/templates/WelcomePage';
import { ReactKeycloakProvider, useKeycloak } from '@react-keycloak/web';
import keycloak from './components/Keycloak';
import { useEffect } from 'react';

function App() {
  return (
    <>
      <ReactKeycloakProvider authClient={keycloak}>
        <BrowserRouter>
          <Routes>
            <Route element={<Header />}>
              <Route index path='/' element={<WelcomePage />} />
              <Route path='/home' element={<ProfilePage />} />
              <Route path='/books' element={<BooksPage />} />  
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

  if (isLoggedIn) {
    return "Logged In";
  } else {
    return "N-AI CE VEDEA AICI";
  }
}

export default App
