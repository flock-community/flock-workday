endpoint GetLogoAll GET /api/logos -> {
  200 -> Logo[]
}
// Served by a plain Spring mapping: wirespec has no binary responses
endpoint GetLogoImage GET /api/logos/{id: String}/image -> {
  200 -> Bytes
  404 -> Unit
}
endpoint PostLogo POST LogoForm /api/logos -> {
  200 -> Logo
  400 -> Error
  409 -> Error
}
endpoint PutLogo PUT LogoForm /api/logos/{id: String} -> {
  200 -> Logo
  400 -> Error
  404 -> Error
  409 -> Error
}
endpoint DeleteLogo DELETE /api/logos/{id: String} -> {
  204 -> Unit
  404 -> Error
}

type LogoName = String(/^(?!\s*$).{1,100}$/g)

type LogoForm {
  name: LogoName,
  image: String?
}
type Logo {
  id: String,
  name: String,
  contentType: String,
  updatedAt: String
}
