import '../styles/WelcomePage.css'

export default function WelcomePage() {
    return (
        <>
            <div className="welcome-container">
                <span>W</span><span>e</span><span>l</span><span>c</span><span>o</span><span>m</span>
                <span>e</span><span> </span><span> </span><span> </span><span> </span><span>f</span>
                <span>e</span><span>l</span><span>l</span><span>o</span><span>w</span><span> </span>
                <span> </span><span> </span><span> </span><span>r</span><span>e</span><span>a</span>
                <span>d</span><span>e</span><span>r</span><span>!</span>
            </div>
            <div className='welcome-page-main-section'>
                <a href="#"><h1><span style={{marginRight: '15px'}}>{">"}</span>Top Books This Month</h1></a>
            </div>
        </>
    )
}