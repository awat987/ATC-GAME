import SwiftUI

struct ContentView: View {
    @State private var counter = 0
    @State private var message = "Welcome to Cursor Test App!"
    @State private var showingAlert = false
    
    var body: some View {
        NavigationView {
            VStack(spacing: 30) {
                
                Image(systemName: "cursorarrow.rays")
                    .resizable()
                    .scaledToFit()
                    .frame(width: 100, height: 100)
                    .foregroundColor(.blue)
                    .padding()
                
                Text(message)
                    .font(.title)
                    .fontWeight(.bold)
                    .multilineTextAlignment(.center)
                    .padding()
                
                Text("Counter: \(counter)")
                    .font(.system(size: 48, weight: .bold, design: .rounded))
                    .foregroundColor(.purple)
                
                HStack(spacing: 20) {
                    Button(action: {
                        counter += 1
                        updateMessage()
                    }) {
                        Label("Increment", systemImage: "plus.circle.fill")
                            .font(.headline)
                            .foregroundColor(.white)
                            .padding()
                            .background(Color.green)
                            .cornerRadius(10)
                    }
                    
                    Button(action: {
                        counter = 0
                        message = "Counter reset!"
                    }) {
                        Label("Reset", systemImage: "arrow.counterclockwise.circle.fill")
                            .font(.headline)
                            .foregroundColor(.white)
                            .padding()
                            .background(Color.red)
                            .cornerRadius(10)
                    }
                }
                
                Button(action: {
                    showingAlert = true
                }) {
                    Label("Show Alert", systemImage: "bell.fill")
                        .font(.headline)
                        .foregroundColor(.white)
                        .padding()
                        .frame(maxWidth: .infinity)
                        .background(Color.orange)
                        .cornerRadius(10)
                }
                .padding(.horizontal, 40)
                
                NavigationLink(destination: SecondView()) {
                    Label("Go to Second View", systemImage: "arrow.right.circle.fill")
                        .font(.headline)
                        .foregroundColor(.white)
                        .padding()
                        .frame(maxWidth: .infinity)
                        .background(Color.blue)
                        .cornerRadius(10)
                }
                .padding(.horizontal, 40)
                
                Spacer()
            }
            .navigationTitle("Cursor Test")
            .alert("Hello from Cursor!", isPresented: $showingAlert) {
                Button("OK", role: .cancel) { }
            } message: {
                Text("This is a test app for the Cursor phone app. Counter is at \(counter).")
            }
        }
    }
    
    private func updateMessage() {
        switch counter {
        case 1:
            message = "Great start!"
        case 5:
            message = "You're on fire!"
        case 10:
            message = "Amazing! Double digits!"
        case 25:
            message = "Wow! 25 taps!"
        case 50:
            message = "Half a hundred! 🎉"
        case 100:
            message = "Century! 💯"
        default:
            if counter > 100 {
                message = "You're unstoppable!"
            }
        }
    }
}

struct SecondView: View {
    @State private var sliderValue: Double = 50
    @State private var isToggleOn = false
    @State private var selectedColor = Color.blue
    
    var body: some View {
        VStack(spacing: 30) {
            Text("Second View")
                .font(.largeTitle)
                .fontWeight(.bold)
            
            VStack(alignment: .leading, spacing: 10) {
                Text("Slider Value: \(Int(sliderValue))")
                    .font(.headline)
                
                Slider(value: $sliderValue, in: 0...100, step: 1)
                    .accentColor(.purple)
            }
            .padding()
            
            Toggle(isOn: $isToggleOn) {
                Text("Toggle Feature")
                    .font(.headline)
            }
            .padding()
            
            VStack(spacing: 15) {
                Text("Select a Color:")
                    .font(.headline)
                
                HStack(spacing: 20) {
                    ColorButton(color: .blue, selectedColor: $selectedColor)
                    ColorButton(color: .red, selectedColor: $selectedColor)
                    ColorButton(color: .green, selectedColor: $selectedColor)
                    ColorButton(color: .orange, selectedColor: $selectedColor)
                    ColorButton(color: .purple, selectedColor: $selectedColor)
                }
            }
            .padding()
            
            RoundedRectangle(cornerRadius: 20)
                .fill(selectedColor)
                .frame(height: 150)
                .overlay(
                    Text("Selected Color")
                        .font(.title2)
                        .fontWeight(.bold)
                        .foregroundColor(.white)
                )
                .padding()
            
            Spacer()
        }
        .padding()
        .navigationTitle("Second View")
        .navigationBarTitleDisplayMode(.inline)
    }
}

struct ColorButton: View {
    let color: Color
    @Binding var selectedColor: Color
    
    var body: some View {
        Button(action: {
            selectedColor = color
        }) {
            Circle()
                .fill(color)
                .frame(width: 50, height: 50)
                .overlay(
                    Circle()
                        .stroke(selectedColor == color ? Color.black : Color.clear, lineWidth: 3)
                )
        }
    }
}

struct ContentView_Previews: PreviewProvider {
    static var previews: some View {
        ContentView()
    }
}
