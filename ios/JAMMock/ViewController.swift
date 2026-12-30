import UIKit
import WebKit
import UniformTypeIdentifiers

/// Local offline scheme handler so localStorage, IndexedDB, PDF.js, and jsPDF work
/// reliably from the bundled `www/` directory with no CORS issues and full offline support.
private final class LocalAppSchemeHandler: NSObject, WKURLSchemeHandler {
    static let scheme = "jammock"
    static let host = "app"
    private let wwwRoot: URL?

    override init() {
        if let res = Bundle.main.resourceURL {
            self.wwwRoot = res.appendingPathComponent("www", isDirectory: true)
        } else {
            self.wwwRoot = nil
        }
        super.init()
    }

    func webView(_ webView: WKWebView, start urlSchemeTask: WKURLSchemeTask) {
        guard let reqURL = urlSchemeTask.request.url,
              let root = wwwRoot else {
            urlSchemeTask.didFailWithError(URLError(.fileDoesNotExist))
            return
        }

        var path = reqURL.path
        if path.isEmpty || path == "/" {
            path = "/index.html"
        }
        while path.hasPrefix("/") { path.removeFirst() }

        // Prevent path traversal outside bundled www/
        let candidate = root.appendingPathComponent(path).standardizedFileURL
        let rootStd = root.standardizedFileURL.path
        guard candidate.path.hasPrefix(rootStd + "/") || candidate.path == rootStd else {
            urlSchemeTask.didFailWithError(URLError(.noPermissionsToReadFile))
            return
        }

        guard var data = try? Data(contentsOf: candidate) else {
            let resp = HTTPURLResponse(url: reqURL, statusCode: 404, httpVersion: "HTTP/1.1", headerFields: nil)!
            urlSchemeTask.didReceive(resp)
            urlSchemeTask.didFinish()
            return
        }

        // Rewrite bundled CDN references in index.html to local vendor files for 100% offline use
        if path == "index.html", var html = String(data: data, encoding: .utf8) {
            html = html.replacingOccurrences(
                of: "https://cdnjs.cloudflare.com/ajax/libs/pdf.js/3.11.174/pdf.min.js",
                with: "./vendor/pdf.min.js"
            )
            html = html.replacingOccurrences(
                of: "https://cdnjs.cloudflare.com/ajax/libs/pdf.js/3.11.174/pdf.worker.min.js",
                with: "./vendor/pdf.worker.min.js"
            )
            html = html.replacingOccurrences(
                of: "https://cdnjs.cloudflare.com/ajax/libs/jspdf/2.5.1/jspdf.umd.min.js",
                with: "./vendor/jspdf.umd.min.js"
            )
            html = html.replacingOccurrences(
                of: "https://cdnjs.cloudflare.com/ajax/libs/jspdf-autotable/3.8.2/jspdf.plugin.autotable.min.js",
                with: "./vendor/jspdf.plugin.autotable.min.js"
            )
            html = html.replacingOccurrences(
                of: "https://cdnjs.cloudflare.com/ajax/libs/pdf-lib/1.17.1/pdf-lib.min.js",
                with: "./vendor/pdf-lib.min.js"
            )
            if let rewritten = html.data(using: .utf8) {
                data = rewritten
            }
        }

        let mime = Self.mimeType(for: candidate.pathExtension)
        let headers: [String: String] = [
            "Content-Type": mime,
            "Content-Length": String(data.count),
            "Cache-Control": "no-cache"
        ]
        if let resp = HTTPURLResponse(url: reqURL, statusCode: 200, httpVersion: "HTTP/1.1", headerFields: headers) {
            urlSchemeTask.didReceive(resp)
            urlSchemeTask.didReceive(data)
            urlSchemeTask.didFinish()
        } else {
            urlSchemeTask.didFailWithError(URLError(.cannotParseResponse))
        }
    }

    func webView(_ webView: WKWebView, stop urlSchemeTask: WKURLSchemeTask) {
        // Responses complete synchronously above.
    }

    private static func mimeType(for ext: String) -> String {
        switch ext.lowercased() {
        case "html", "htm": return "text/html; charset=utf-8"
        case "js", "mjs": return "application/javascript; charset=utf-8"
        case "css": return "text/css; charset=utf-8"
        case "json", "webmanifest": return "application/json; charset=utf-8"
        case "png": return "image/png"
        case "jpg", "jpeg": return "image/jpeg"
        case "svg": return "image/svg+xml"
        case "ico": return "image/x-icon"
        case "woff2": return "font/woff2"
        case "wasm": return "application/wasm"
        default:
            if let ut = UTType(filenameExtension: ext), let m = ut.preferredMIMEType {
                return m
            }
            return "application/octet-stream"
        }
    }
}

/// Non-focusable secure UITextField whose internal canvas layer hides child views
/// from iOS/iPadOS system screenshots and screen recordings.
private final class SecureCanvasField: UITextField {
    override var canBecomeFirstResponder: Bool { false }

    override func hitTest(_ point: CGPoint, with event: UIEvent?) -> UIView? {
        for sub in subviews.reversed() {
            let p = sub.convert(point, from: self)
            if let hit = sub.hitTest(p, with: event) {
                return hit
            }
        }
        return nil
    }
}

final class ViewController: UIViewController, WKNavigationDelegate, WKUIDelegate, WKScriptMessageHandler, UITextFieldDelegate {
    private var webView: WKWebView!
    private var secureField: SecureCanvasField?
    private weak var secureCanvas: UIView?
    private let shieldView = UIView()
    private let shieldLabel = UILabel()
    private let toastLabel = UILabel()
    private var toastHideWork: DispatchWorkItem?
    private var examActive = false
    private let schemeHandler = LocalAppSchemeHandler()

    // True full-screen: hides iPadOS/iOS status bar (time, date, Wi-Fi, battery)
    override var prefersStatusBarHidden: Bool { true }
    override var preferredStatusBarUpdateAnimation: UIStatusBarUpdateAnimation { .fade }
    override var prefersHomeIndicatorAutoHidden: Bool { true }
    override var preferredScreenEdgesDeferringSystemGestures: UIRectEdge { .all }

    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = .white
        modalPresentationCapturesStatusBarAppearance = true
        UIApplication.shared.isIdleTimerDisabled = examActive

        setupWebView()
        setupSecureContainer()
        setupPrivacyShield()
        setupToast()
        registerObservers()
        updateCaptureShield()

        if let startURL = URL(string: "\(LocalAppSchemeHandler.scheme)://\(LocalAppSchemeHandler.host)/index.html") {
            webView.load(URLRequest(url: startURL))
        }
    }

    override func viewDidAppear(_ animated: Bool) {
        super.viewDidAppear(animated)
        setNeedsStatusBarAppearanceUpdate()
        setNeedsUpdateOfHomeIndicatorAutoHidden()
        setNeedsUpdateOfScreenEdgesDeferringSystemGestures()
        UIApplication.shared.isIdleTimerDisabled = examActive
        updateCaptureShield()
    }

    override func viewDidLayoutSubviews() {
        super.viewDidLayoutSubviews()
        if let sf = secureField, let canvas = secureCanvas {
            sf.frame = view.bounds
            canvas.frame = sf.bounds
            webView.frame = canvas.bounds
        } else {
            webView.frame = view.bounds
        }
        shieldView.frame = view.bounds
    }

    deinit {
        NotificationCenter.default.removeObserver(self)
        UIApplication.shared.isIdleTimerDisabled = false
        webView?.configuration.userContentController.removeScriptMessageHandler(forName: "iOSBridge")
    }

    private func setupWebView() {
        let ucc = WKUserContentController()
        ucc.add(self, name: "iOSBridge")

        let appVer = (Bundle.main.infoDictionary?["CFBundleShortVersionString"] as? String) ?? ""
        let safeVer = appVer.replacingOccurrences(of: "'", with: "")
        let helperJS = """
        (function(){
          if(window.__jamIOSInit)return;
          window.__jamIOSInit=true;
          window.__jamIOSVersion='\(safeVer)';
          try{Object.defineProperty(navigator,'standalone',{get:()=>true,configurable:true});}catch(e){}
          const hideInstall=()=>{
            const ib=document.getElementById('bInstall');if(ib)ib.classList.add('hide');
            const fs=document.getElementById('bFS');if(fs)fs.classList.add('hide');
          };
          if(document.readyState==='loading')document.addEventListener('DOMContentLoaded',hideInstall);
          else hideInstall();
          setInterval(hideInstall,1500);

          const postSave=(base64,filename,mimeType)=>{
            try{
              window.webkit.messageHandlers.iOSBridge.postMessage({
                action:'saveFile',
                data:base64||'',
                filename:filename||'download',
                mimeType:mimeType||'application/octet-stream'
              });
            }catch(e){}
          };

          const origClick=HTMLAnchorElement.prototype.click;
          HTMLAnchorElement.prototype.click=function(){
            if(this.download && this.href && this.href.startsWith('blob:')){
              const fn=this.download||'jam-export.json';
              const href=this.href;
              fetch(href).then(r=>r.blob()).then(b=>{
                const fr=new FileReader();
                fr.onloadend=()=>{
                  const s=String(fr.result||'');
                  const i=s.indexOf(',');
                  postSave(i>=0?s.slice(i+1):'',fn,b.type||'application/octet-stream');
                };
                fr.readAsDataURL(b);
              }).catch(()=>{});
              return;
            }
            return origClick.apply(this,arguments);
          };

          setInterval(()=>{
            if(window.jspdf && window.jspdf.jsPDF && !window.jspdf.jsPDF.prototype.__jamIOSHooked){
              window.jspdf.jsPDF.prototype.__jamIOSHooked=true;
              const origSave=window.jspdf.jsPDF.prototype.save;
              window.jspdf.jsPDF.prototype.save=function(name){
                try{
                  const d=this.output('datauristring');
                  const i=d.indexOf(',');
                  postSave(i>=0?d.slice(i+1):'',name||'result.pdf','application/pdf');
                  return this;
                }catch(e){
                  return origSave.apply(this,arguments);
                }
              };
            }
          },600);
        })();
        """
        let script = WKUserScript(source: helperJS, injectionTime: .atDocumentEnd, forMainFrameOnly: true)
        ucc.addUserScript(script)

        let config = WKWebViewConfiguration()
        config.setURLSchemeHandler(schemeHandler, forURLScheme: LocalAppSchemeHandler.scheme)
        config.userContentController = ucc
        config.websiteDataStore = .default()
        config.allowsInlineMediaPlayback = true
        config.preferences.javaScriptCanOpenWindowsAutomatically = false

        let wv = WKWebView(frame: view.bounds, configuration: config)
        wv.navigationDelegate = self
        wv.uiDelegate = self
        wv.backgroundColor = .white
        wv.isOpaque = true
        wv.scrollView.contentInsetAdjustmentBehavior = .never
        wv.scrollView.bounces = false
        wv.allowsBackForwardNavigationGestures = false
        self.webView = wv
    }

    private func setupSecureContainer() {
        let sf = SecureCanvasField(frame: view.bounds)
        sf.isSecureTextEntry = false
        sf.isUserInteractionEnabled = true
        sf.backgroundColor = .white
        sf.borderStyle = .none
        sf.textColor = .clear
        sf.tintColor = .clear
        sf.delegate = self
        sf.clipsToBounds = true
        sf.layoutIfNeeded()

        if let canvas = sf.subviews.first(where: { String(describing: type(of: $0)).contains("Canvas") }) ?? sf.subviews.first {
            canvas.isUserInteractionEnabled = true
            canvas.frame = sf.bounds
            view.addSubview(sf)
            canvas.addSubview(webView)
            webView.frame = canvas.bounds
            webView.autoresizingMask = [.flexibleWidth, .flexibleHeight]
            self.secureField = sf
            self.secureCanvas = canvas
        } else {
            // Fallback on future iOS versions if internal secure subview changes
            view.addSubview(webView)
            webView.frame = view.bounds
            webView.autoresizingMask = [.flexibleWidth, .flexibleHeight]
        }
    }

    private func setExamProtection(_ active: Bool) {
        examActive = active
        DispatchQueue.main.async { [weak self] in
            guard let self = self else { return }
            self.secureField?.isSecureTextEntry = active
            UIApplication.shared.isIdleTimerDisabled = active
            self.updateCaptureShield()
        }
    }

    private func setupPrivacyShield() {
        shieldView.backgroundColor = UIColor(red: 0.06, green: 0.09, blue: 0.16, alpha: 1.0)
        shieldView.frame = view.bounds
        shieldView.autoresizingMask = [.flexibleWidth, .flexibleHeight]
        shieldView.isHidden = true

        shieldLabel.text = "Screen Protected\n\nScreen recording, mirroring, and preview capture are restricted during the exam."
        shieldLabel.textColor = .white
        shieldLabel.font = .systemFont(ofSize: 18, weight: .semibold)
        shieldLabel.textAlignment = .center
        shieldLabel.numberOfLines = 0
        shieldLabel.translatesAutoresizingMaskIntoConstraints = false

        shieldView.addSubview(shieldLabel)
        NSLayoutConstraint.activate([
            shieldLabel.leadingAnchor.constraint(greaterThanOrEqualTo: shieldView.leadingAnchor, constant: 32),
            shieldLabel.trailingAnchor.constraint(lessThanOrEqualTo: shieldView.trailingAnchor, constant: -32),
            shieldLabel.centerXAnchor.constraint(equalTo: shieldView.centerXAnchor),
            shieldLabel.centerYAnchor.constraint(equalTo: shieldView.centerYAnchor)
        ])
        view.addSubview(shieldView)
    }

    private func setupToast() {
        toastLabel.backgroundColor = UIColor(red: 0.78, green: 0.15, blue: 0.15, alpha: 0.96)
        toastLabel.textColor = .white
        toastLabel.font = .systemFont(ofSize: 14, weight: .semibold)
        toastLabel.textAlignment = .center
        toastLabel.numberOfLines = 2
        toastLabel.layer.cornerRadius = 14
        toastLabel.layer.masksToBounds = true
        toastLabel.alpha = 0
        toastLabel.translatesAutoresizingMaskIntoConstraints = false
        view.addSubview(toastLabel)

        NSLayoutConstraint.activate([
            toastLabel.topAnchor.constraint(equalTo: view.topAnchor, constant: 24),
            toastLabel.centerXAnchor.constraint(equalTo: view.centerXAnchor),
            toastLabel.widthAnchor.constraint(lessThanOrEqualTo: view.widthAnchor, constant: -40),
            toastLabel.heightAnchor.constraint(greaterThanOrEqualToConstant: 44)
        ])
    }

    private func showToast(_ text: String) {
        toastHideWork?.cancel()
        toastLabel.text = "  \(text)  "
        UIView.animate(withDuration: 0.2) {
            self.toastLabel.alpha = 1
        }
        let work = DispatchWorkItem { [weak self] in
            UIView.animate(withDuration: 0.25) {
                self?.toastLabel.alpha = 0
            }
        }
        toastHideWork = work
        DispatchQueue.main.asyncAfter(deadline: .now() + 2.6, execute: work)
    }

    private func registerObservers() {
        let nc = NotificationCenter.default
        nc.addObserver(self, selector: #selector(onCaptureChanged), name: UIScreen.capturedDidChangeNotification, object: nil)
        nc.addObserver(self, selector: #selector(onScreenshotTaken), name: UIApplication.userDidTakeScreenshotNotification, object: nil)
        nc.addObserver(self, selector: #selector(onWillResignActive), name: UIApplication.willResignActiveNotification, object: nil)
        nc.addObserver(self, selector: #selector(onDidBecomeActive), name: UIApplication.didBecomeActiveNotification, object: nil)
    }

    private func currentScreenIsCaptured() -> Bool {
        if let screen = view.window?.windowScene?.screen {
            return screen.isCaptured
        }
        return UIScreen.main.isCaptured
    }

    private func updateCaptureShield() {
        if !examActive {
            shieldView.isHidden = true
            return
        }
        let captured = currentScreenIsCaptured()
        shieldView.isHidden = !captured
    }

    @objc private func onCaptureChanged() {
        updateCaptureShield()
    }

    @objc private func onWillResignActive() {
        if examActive {
            shieldView.isHidden = false
        }
    }

    @objc private func onDidBecomeActive() {
        updateCaptureShield()
        setNeedsStatusBarAppearanceUpdate()
        UIApplication.shared.isIdleTimerDisabled = examActive
    }

    @objc private func onScreenshotTaken() {
        guard examActive else { return }
        showToast("Screenshots are restricted during the exam.")
        webView.evaluateJavaScript("window.__onNativeScreenshot && window.__onNativeScreenshot();", completionHandler: nil)
    }

    // Never let the wrapper secure field become first responder
    func textFieldShouldBeginEditing(_ textField: UITextField) -> Bool {
        return false
    }

    // MARK: - WKScriptMessageHandler
    func userContentController(_ userContentController: WKUserContentController, didReceive message: WKScriptMessage) {
        guard message.name == "iOSBridge",
              let body = message.body as? [String: Any],
              let action = body["action"] as? String else {
            return
        }
        if action == "saveFile" {
            let b64 = body["data"] as? String ?? ""
            let rawName = body["filename"] as? String ?? "export"
            saveAndShareFile(base64: b64, filename: rawName, text: nil)
        } else if action == "shareFile" {
            let b64 = body["data"] as? String ?? ""
            let rawName = body["filename"] as? String ?? "result.pdf"
            let text = body["text"] as? String
            saveAndShareFile(base64: b64, filename: rawName, text: text)
        } else if action == "setExamActive" {
            let active = (body["active"] as? Bool) ?? false
            setExamProtection(active)
        } else if action == "openExternalUrl",
                  let rawURL = body["url"] as? String,
                  rawURL.hasPrefix("https://"),
                  let url = URL(string: rawURL) {
            UIApplication.shared.open(url)
        }
    }

    private func saveAndShareFile(base64: String, filename: String, text: String?) {
        guard let data = Data(base64Encoded: base64, options: .ignoreUnknownCharacters) else {
            showToast("Could not prepare file for sharing.")
            return
        }
        let safeName = filename
            .replacingOccurrences(of: "/", with: "_")
            .replacingOccurrences(of: "\\", with: "_")
            .trimmingCharacters(in: .whitespacesAndNewlines)
        let finalName = safeName.isEmpty ? "jam-export" : safeName
        let tmpURL = FileManager.default.temporaryDirectory.appendingPathComponent(finalName)
        do {
            try data.write(to: tmpURL, options: .atomic)
            var items: [Any] = [tmpURL]
            if let t = text, !t.isEmpty {
                items.insert(t, at: 0)
            }
            let avc = UIActivityViewController(activityItems: items, applicationActivities: nil)
            if let pop = avc.popoverPresentationController {
                pop.sourceView = view
                pop.sourceRect = CGRect(x: view.bounds.midX, y: view.bounds.maxY - 60, width: 1, height: 1)
                pop.permittedArrowDirections = []
            }
            present(avc, animated: true)
        } catch {
            showToast("Failed to save file.")
        }
    }

    // MARK: - WKNavigationDelegate
    func webView(
        _ webView: WKWebView,
        decidePolicyFor navigationAction: WKNavigationAction,
        decisionHandler: @escaping (WKNavigationActionPolicy) -> Void
    ) {
        guard let url = navigationAction.request.url else {
            decisionHandler(.allow)
            return
        }
        if url.scheme == LocalAppSchemeHandler.scheme || url.scheme == "about" || url.scheme == "blob" || url.scheme == "data" {
            decisionHandler(.allow)
            return
        }
        if url.scheme == "http" || url.scheme == "https" {
            if navigationAction.navigationType == .linkActivated {
                UIApplication.shared.open(url)
                decisionHandler(.cancel)
                return
            }
        }
        decisionHandler(.allow)
    }

    // MARK: - WKUIDelegate (native alert / confirm / prompt)
    func webView(_ webView: WKWebView, runJavaScriptAlertPanelWithMessage message: String, initiatedByFrame frame: WKFrameInfo, completionHandler: @escaping () -> Void) {
        let ac = UIAlertController(title: nil, message: message, preferredStyle: .alert)
        ac.addAction(UIAlertAction(title: "OK", style: .default) { _ in completionHandler() })
        present(ac, animated: true)
    }

    func webView(_ webView: WKWebView, runJavaScriptConfirmPanelWithMessage message: String, initiatedByFrame frame: WKFrameInfo, completionHandler: @escaping (Bool) -> Void) {
        let ac = UIAlertController(title: nil, message: message, preferredStyle: .alert)
        ac.addAction(UIAlertAction(title: "Cancel", style: .cancel) { _ in completionHandler(false) })
        ac.addAction(UIAlertAction(title: "OK", style: .default) { _ in completionHandler(true) })
        present(ac, animated: true)
    }

    func webView(_ webView: WKWebView, runJavaScriptTextInputPanelWithPrompt prompt: String, defaultText: String?, initiatedByFrame frame: WKFrameInfo, completionHandler: @escaping (String?) -> Void) {
        let ac = UIAlertController(title: nil, message: prompt, preferredStyle: .alert)
        ac.addTextField { tf in tf.text = defaultText }
        ac.addAction(UIAlertAction(title: "Cancel", style: .cancel) { _ in completionHandler(nil) })
        ac.addAction(UIAlertAction(title: "OK", style: .default) { _ in completionHandler(ac.textFields?.first?.text) })
        present(ac, animated: true)
    }
}
