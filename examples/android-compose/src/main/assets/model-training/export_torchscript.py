# pyrefly: ignore [missing-import]
import torch
import torch.nn as nn
from torchvision import models, transforms
from PIL import Image
import numpy as np
import requests
import os
from tqdm import tqdm
from io import BytesIO

# 1. SETUP & DOWNLOAD CHECKPOINT
device = "cuda" if torch.cuda.is_available() else "cpu"
checkpoint_url = "https://huggingface.co/Xicor9/efficientnet-b0-ffpp-c23/resolve/main/efficientnet_b0_ffpp_c23.pth"
checkpoint_path = "efficientnet_b0_ffpp_c23.pth"

if not os.path.exists(checkpoint_path):
    print(f"Downloading checkpoint to {checkpoint_path}...")
    r = requests.get(checkpoint_url, stream=True)
    total = int(r.headers.get("content-length", 0))
    with open(checkpoint_path, "wb") as f, tqdm(total=total, unit="B", unit_scale=True) as bar:
        for chunk in r.iter_content(chunk_size=8192):
            f.write(chunk)
            bar.update(len(chunk))

# 2. REBUILD MODEL
model = models.efficientnet_b0(weights=None)
model.classifier[1] = nn.Linear(model.classifier[1].in_features, 2)
model.load_state_dict(torch.load(checkpoint_path, map_location=device))
model.to(device)
model.eval()
print("✅ Model loaded successfully")

# 3. EXPORT TO INT8 (TorchScript Quantized)
model_cpu = models.efficientnet_b0(weights=None)
model_cpu.classifier[1] = nn.Linear(model_cpu.classifier[1].in_features, 2)
model_cpu.load_state_dict(torch.load(checkpoint_path, map_location="cpu"))
model_cpu.eval()

dummy_input = torch.randn(1, 3, 224, 224)
traced = torch.jit.trace(model_cpu, dummy_input)
quantized = torch.quantization.quantize_dynamic(traced, {nn.Linear}, dtype=torch.qint8)

output_pt = "nexus_deepfake_v1_int8.pt"
torch.jit.save(quantized, output_pt)
print(f"✅ Saved INT8 model: {output_pt} ({os.path.getsize(output_pt)/1e6:.1f} MB)")

# 4. FINAL EVALUATION (OFFLINE SYNTHETIC TEST)
exported = torch.jit.load(output_pt, map_location=device)
exported.eval()

transform = transforms.Compose([
    transforms.Resize((224, 224)),
    transforms.ToTensor(),
    transforms.Normalize(mean=[0.485, 0.456, 0.406], std=[0.229, 0.224, 0.225])
])

def make_face_like(brightness=128, noise=20):
    arr = np.zeros((224, 224, 3), dtype=np.uint8)
    arr[:, :] = brightness // 3
    for y in range(224):
        for x in range(224):
            if ((x-112)**2 / 60**2 + (y-112)**2 / 80**2) < 1:
                arr[y, x] = np.clip(brightness + np.random.randint(-noise, noise, 3), 0, 255)
    return Image.fromarray(arr)

test_images = [
    ("Synthetic face (Natural)", make_face_like(180, 15)),
    ("Synthetic face (Dark)", make_face_like(90, 10)),
    ("Random Noise", Image.fromarray(np.random.randint(0,255,(224,224,3), dtype=np.uint8)))
]

print("\n" + "="*50)
print(f"{'Input':<25} {'pFake(pth)':>10} {'pFake(pt)':>10}")
print("="*50)
for desc, img in test_images:
    x = transform(img).unsqueeze(0).to(device)
    with torch.no_grad():
        p1 = torch.softmax(model(x), dim=1)[0][1].item()
        p2 = torch.softmax(exported(x), dim=1)[0][1].item()
    print(f"{desc:<25} {p1:>10.4f} {p2:>10.4f}")
